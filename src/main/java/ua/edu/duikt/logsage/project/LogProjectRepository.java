package ua.edu.duikt.logsage.project;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LogProjectRepository extends JpaRepository<LogProject, Long> {
    Optional<LogProject> findByNameIgnoreCase(String name);
}
