package ua.edu.duikt.logsage.analysis;

import jakarta.persistence.*;

@Entity
@Table(name = "findings", indexes = @Index(name = "idx_finding_signature", columnList = "signature"))
public class Finding {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "report_id", nullable = false)
    private AnalysisReport report;
    @Column(nullable = false, length = 64)
    private String signature;
    @Column(nullable = false, length = 48)
    private String category;
    @Column(nullable = false, length = 12)
    private String severity;
    @Column(nullable = false, length = 700)
    private String message;
    @Column(nullable = false)
    private int occurrenceCount;
    @Column(nullable = false)
    private int firstLineNumber;
    @Column(nullable = false, length = 120)
    private String exampleLineNumbers;
    @Column(length = 700)
    private String topFrame;
    @Column(nullable = false, length = 700)
    private String recommendation;

    protected Finding() { }
    public Finding(AnalysisReport report, String signature, String category, String severity,
                   String message, int occurrenceCount, int firstLineNumber, String exampleLineNumbers, String topFrame, String recommendation) {
        this.report=report; this.signature=signature; this.category=category; this.severity=severity;
        this.message=message; this.occurrenceCount=occurrenceCount; this.firstLineNumber=firstLineNumber; this.exampleLineNumbers=exampleLineNumbers;
        this.topFrame=topFrame; this.recommendation=recommendation;
    }
    public Long getId() { return id; }
    public AnalysisReport getReport() { return report; }
    public String getSignature() { return signature; }
    public String getCategory() { return category; }
    public String getSeverity() { return severity; }
    public String getMessage() { return message; }
    public int getOccurrenceCount() { return occurrenceCount; }
    public int getFirstLineNumber() { return firstLineNumber; }
    public String getExampleLineNumbers() { return exampleLineNumbers; }
    public String getTopFrame() { return topFrame; }
    public String getRecommendation() { return recommendation; }
}
