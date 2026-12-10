package ua.edu.duikt.logsage.analysis;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FindingRepository extends JpaRepository<Finding, Long> {
    List<Finding> findByReportIdOrderBySeverityAscFirstLineNumberAsc(Long reportId);
}
