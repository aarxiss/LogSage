package ua.edu.duikt.logsage.analysis;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnalysisReportRepository extends JpaRepository<AnalysisReport, Long> {
    List<AnalysisReport> findByProjectIdOrderByAnalyzedAtDesc(Long projectId);
}
