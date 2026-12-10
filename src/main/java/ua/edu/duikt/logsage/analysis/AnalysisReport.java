package ua.edu.duikt.logsage.analysis;

import ua.edu.duikt.logsage.project.LogProject;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "analysis_reports")
public class AnalysisReport {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private LogProject project;
    @Column(nullable = false, length = 180)
    private String originalFilename;
    @Column(nullable = false)
    private Instant analyzedAt = Instant.now();
    private int totalFindings;
    private int criticalCount;
    private int highCount;
    private int mediumCount;
    private int lowCount;

    protected AnalysisReport() { }
    public AnalysisReport(LogProject project, String filename) {
        this.project = project; this.originalFilename = filename;
    }
    public void setCounts(int total, int critical, int high, int medium, int low) {
        this.totalFindings=total; this.criticalCount=critical; this.highCount=high; this.mediumCount=medium; this.lowCount=low;
    }
    public Long getId() { return id; }
    public LogProject getProject() { return project; }
    public String getOriginalFilename() { return originalFilename; }
    public Instant getAnalyzedAt() { return analyzedAt; }
    public int getTotalFindings() { return totalFindings; }
    public int getCriticalCount() { return criticalCount; }
    public int getHighCount() { return highCount; }
    public int getMediumCount() { return mediumCount; }
    public int getLowCount() { return lowCount; }
}
