package ua.edu.duikt.logsage.analysis;

import java.time.Instant;
import java.util.List;

public record ReportResponse(Long id, Long projectId, String projectName, String originalFilename, Instant analyzedAt,
                             int totalFindings, int criticalCount, int highCount, int mediumCount, int lowCount,
                             List<FindingResponse> findings) {
    public static ReportResponse from(AnalysisReport r, List<Finding> findings) {
        return new ReportResponse(r.getId(),r.getProject().getId(),r.getProject().getName(),r.getOriginalFilename(),r.getAnalyzedAt(),
                r.getTotalFindings(),r.getCriticalCount(),r.getHighCount(),r.getMediumCount(),r.getLowCount(),findings.stream().map(FindingResponse::from).toList());
    }
}
