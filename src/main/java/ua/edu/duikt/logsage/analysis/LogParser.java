package ua.edu.duikt.logsage.analysis;

import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Groups repeated log failures by normalized message and top stack frame. */
@Component
public class LogParser {
    private static final Pattern LEVEL = Pattern.compile("\\b(TRACE|DEBUG|INFO|WARN|WARNING|ERROR|FATAL|SEVERE)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern STACK = Pattern.compile("^\\s*at\\s+(.+?)\\(.*\\)\\s*$");
    private static final Pattern TIMESTAMP = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}[T ]\\S+\\s+");
    private static final int EXAMPLE_LIMIT = 5;

    public List<ParsedFinding> parse(String content) {
        Map<String, ParsedFinding> grouped = new LinkedHashMap<>();
        String[] lines = content.split("\\R", -1);
        String currentMessage = null;
        String topFrame = "";
        int currentLine = 0;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            Matcher frame = STACK.matcher(line);
            if (frame.matches()) {
                if (topFrame.isEmpty()) topFrame = frame.group(1).trim();
                continue;
            }
            Matcher level = LEVEL.matcher(line);
            if (!level.find()) continue;
            String severity = normalizeSeverity(level.group(1));
            if (severity.equals("LOW")) continue;
            String message = TIMESTAMP.matcher(line).replaceFirst("").trim();
            Matcher cleanLevel = LEVEL.matcher(message);
            if (cleanLevel.find()) message = message.substring(cleanLevel.end()).trim();
            int separator = message.lastIndexOf(" - ");
            if (separator >= 0) message = message.substring(separator + 3).trim();
            else message = message.replaceFirst("^\\s*[:\\-]?\\s*", "").trim();
            if (message.isBlank()) message = line.trim();
            currentMessage = message;
            currentLine = i + 1;
            topFrame = "";
            // Capture stack lines immediately after this header so the top frame participates in its signature.
            for (int j = i + 1; j < Math.min(lines.length, i + 12); j++) {
                Matcher next = STACK.matcher(lines[j]);
                if (next.matches()) { topFrame = next.group(1).trim(); break; }
                if (LEVEL.matcher(lines[j]).find()) break;
            }
            String category = categorize(message);
            String normalized = message.toLowerCase(Locale.ROOT)
                    .replaceAll("0x[0-9a-f]+", "<hex>")
                    .replaceAll("\\b\\d{2,}\\b", "<n>")
                    .replaceAll("(?:[A-Za-z]:)?[/\\\\][^ ]+", "<path>")
                    .replaceAll("\\s+", " ").trim();
            String signature = sha256(category + "|" + normalized + "|" + topFrame);
            ParsedFinding found = grouped.get(signature);
            if (found == null) {
                found = new ParsedFinding(signature, category, severity, clip(message, 700), 0, currentLine,
                        clip(topFrame, 700), recommendation(category));
                grouped.put(signature, found);
            }
            found.occurrenceCount++;
            if (found.examples.size() < EXAMPLE_LIMIT) found.examples.add(currentLine);
            if (rank(severity) > rank(found.severity)) found.severity = severity;
        }
        return new ArrayList<>(grouped.values());
    }

    private String normalizeSeverity(String level) {
        return switch (level.toUpperCase(Locale.ROOT)) {
            case "FATAL", "SEVERE" -> "CRITICAL";
            case "ERROR" -> "HIGH";
            case "WARN", "WARNING" -> "MEDIUM";
            default -> "LOW";
        };
    }
    private int rank(String value) { return switch (value) { case "CRITICAL" -> 4; case "HIGH" -> 3; case "MEDIUM" -> 2; default -> 1; }; }
    private String categorize(String text) {
        String s = text.toLowerCase(Locale.ROOT);
        if (s.contains("outofmemory") || s.contains("out of memory")) return "MEMORY_EXHAUSTION";
        if (s.contains("classnotfound") || s.contains("nosuchmethod") || s.contains("noclassdeffound")) return "DEPENDENCY_FAILURE";
        if (s.contains("sql") || s.contains("database") || s.contains("jdbc") || s.contains("connection refused")) return "DATABASE_OR_CONNECTION";
        if (s.contains("timeout") || s.contains("timed out")) return "TIMEOUT";
        if (s.contains("permission") || s.contains("access denied")) return "PERMISSION_FAILURE";
        if (s.contains("nullpointer") || s.contains("null pointer")) return "NULL_REFERENCE";
        return "APPLICATION_ERROR";
    }
    private String recommendation(String category) {
        return switch (category) {
            case "MEMORY_EXHAUSTION" -> "Перевірте витік пам’яті та налаштування heap; зіставте момент збою з навантаженням і профілем пам’яті.";
            case "DEPENDENCY_FAILURE" -> "Перевірте склад classpath, сумісність версій бібліотек та наявність потрібного класу або методу.";
            case "TIMEOUT" -> "Перевірте час відповіді залежного сервісу, мережеві затримки та граничні значення тайм-аутів.";
            case "DATABASE_OR_CONNECTION" -> "Перевірте доступність БД, параметри підключення, пул з’єднань і стан міграцій.";
            case "PERMISSION_FAILURE" -> "Перевірте права облікового запису процесу на ресурс і налаштування політик доступу.";
            case "NULL_REFERENCE" -> "Перевірте контракт методу та місце ініціалізації об’єкта перед його використанням.";
            default -> "Перегляньте повний stack trace, контекст запиту та найближчі події до першого рядка помилки.";
        };
    }
    private String sha256(String input) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8))); }
        catch (Exception e) { throw new IllegalStateException("SHA-256 is unavailable", e); }
    }
    private String clip(String value, int max) { return value.length() <= max ? value : value.substring(0, max); }

    public static class ParsedFinding {
        private final String signature, category, message, topFrame, recommendation;
        private String severity;
        private int occurrenceCount, firstLineNumber;
        private final List<Integer> examples = new ArrayList<>();
        ParsedFinding(String signature, String category, String severity, String message, int count,
                      int line, String topFrame, String recommendation) {
            this.signature=signature; this.category=category; this.severity=severity; this.message=message;
            this.occurrenceCount=count; this.firstLineNumber=line; this.topFrame=topFrame; this.recommendation=recommendation;
        }
        public String getSignature(){return signature;} public String getCategory(){return category;}
        public String getSeverity(){return severity;} public String getMessage(){return message;}
        public int getOccurrenceCount(){return occurrenceCount;} public int getFirstLineNumber(){return firstLineNumber;}
        public String getTopFrame(){return topFrame;} public String getRecommendation(){return recommendation;}
        public List<Integer> getExamples(){return List.copyOf(examples);}
    }
}
