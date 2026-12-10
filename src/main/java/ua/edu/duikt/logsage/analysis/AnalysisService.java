package ua.edu.duikt.logsage.analysis;

import ua.edu.duikt.logsage.project.LogProject;
import ua.edu.duikt.logsage.project.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class AnalysisService {
    public static final long MAX_FILE_BYTES = 10L * 1024 * 1024;
    private final ProjectService projects;
    private final AnalysisReportRepository reports;
    private final FindingRepository findings;
    private final LogParser parser;

    public AnalysisService(ProjectService projects, AnalysisReportRepository reports, FindingRepository findings, LogParser parser) {
        this.projects=projects; this.reports=reports; this.findings=findings; this.parser=parser;
    }

    public ReportResponse analyze(long projectId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new InvalidLogException("Оберіть непорожній файл .log або .txt");
        if (file.getSize() > MAX_FILE_BYTES) throw new InvalidLogException("Максимальний розмір файлу — 10 МБ");
        String filename=file.getOriginalFilename()==null ? "log.txt" : file.getOriginalFilename();
        String lower=filename.toLowerCase(Locale.ROOT);
        if (!lower.endsWith(".log") && !lower.endsWith(".txt")) throw new InvalidLogException("Підтримуються лише файли .log та .txt");
        final String text;
        try { text = StandardCharsets.UTF_8.decode(java.nio.ByteBuffer.wrap(file.getBytes())).toString(); }
        catch (IOException e) { throw new InvalidLogException("Не вдалося прочитати файл журналу"); }
        List<LogParser.ParsedFinding> parsed=parser.parse(text);
        LogProject project=projects.require(projectId);
        AnalysisReport report=new AnalysisReport(project, filename);
        int critical=0, high=0, medium=0, low=0;
        for (var f:parsed) switch(f.getSeverity()) {
            case "CRITICAL" -> critical++;
            case "HIGH" -> high++;
            case "MEDIUM" -> medium++;
            default -> low++;
        }
        report.setCounts(parsed.size(),critical,high,medium,low);
        report=reports.save(report);
        AnalysisReport saved=report;
        List<Finding> savedFindings=parsed.stream().map(f->new Finding(saved,f.getSignature(),f.getCategory(),f.getSeverity(),f.getMessage(),
                f.getOccurrenceCount(),f.getFirstLineNumber(),f.getExamples().stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(", ")),
                f.getTopFrame(),f.getRecommendation())).map(findings::save).toList();
        return ReportResponse.from(report,savedFindings);
    }

    @Transactional(readOnly=true)
    public List<ReportResponse> history(long projectId) {
        projects.require(projectId);
        return reports.findByProjectIdOrderByAnalyzedAtDesc(projectId).stream()
                .map(r->ReportResponse.from(r,findings.findByReportIdOrderBySeverityAscFirstLineNumberAsc(r.getId()))).toList();
    }
    @Transactional(readOnly=true)
    public ReportResponse get(long id) {
        AnalysisReport r=reports.findById(id).orElseThrow(()->new ReportNotFoundException(id));
        return ReportResponse.from(r,findings.findByReportIdOrderBySeverityAscFirstLineNumberAsc(id));
    }
    @Transactional(readOnly=true)
    public String markdown(long id) {
        ReportResponse r=get(id);
        StringBuilder out=new StringBuilder("# Звіт LogSage: ").append(r.originalFilename()).append("\n\n")
                .append("Проєкт: ").append(r.projectName()).append("\n\n")
                .append("Знахідок: ").append(r.totalFindings()).append(" (critical ").append(r.criticalCount())
                .append(", high ").append(r.highCount()).append(", medium ").append(r.mediumCount()).append(")\n\n");
        for (var f:r.findings()) out.append("## ").append(f.severity()).append(" · ").append(f.category()).append("\n")
                .append("Рядок ").append(f.firstLineNumber()).append("; повторень: ").append(f.occurrenceCount()).append("\n\n")
                .append(f.message()).append("\n\nРекомендація: ").append(f.recommendation()).append("\n\n");
        return out.toString();
    }
    public static class InvalidLogException extends RuntimeException { public InvalidLogException(String m){super(m);} }
    public static class ReportNotFoundException extends RuntimeException { public ReportNotFoundException(long id){super("Звіт з ID " + id + " не знайдено");} }
}
