package ua.edu.duikt.logsage.analysis;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class LogParserTest {
    private final LogParser parser = new LogParser();

    @Test
    void groupsRepeatedFailuresAndKeepsFirstSourceLine() {
        String log = "2026-12-10 11:10:00 ERROR [api-1] ua.app.DbClient - Connection refused after 120 ms\n"
                + "    at ua.app.DbClient.open(DbClient.java:42)\n"
                + "2026-12-10 11:11:00 ERROR [api-2] ua.app.DbClient - Connection refused after 430 ms\n"
                + "    at ua.app.DbClient.open(DbClient.java:42)\n";
        var result = parser.parse(log);
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getCategory()).isEqualTo("DATABASE_OR_CONNECTION");
        assertThat(result.getFirst().getSeverity()).isEqualTo("HIGH");
        assertThat(result.getFirst().getOccurrenceCount()).isEqualTo(2);
        assertThat(result.getFirst().getFirstLineNumber()).isEqualTo(1);
        assertThat(result.getFirst().getExamples()).containsExactly(1, 3);
    }

    @Test
    void recommendsMemoryCheckForOutOfMemory() {
        var result = parser.parse("2026-12-10T09:00:00Z FATAL java.lang.OutOfMemoryError: Java heap space\n");
        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getSeverity()).isEqualTo("CRITICAL");
        assertThat(result.getFirst().getRecommendation()).contains("витік пам’яті");
    }

    @Test
    void ignoresInformationalAndDebugLines() {
        assertThat(parser.parse("INFO service started\nDEBUG cache populated\n")).isEmpty();
    }
}
