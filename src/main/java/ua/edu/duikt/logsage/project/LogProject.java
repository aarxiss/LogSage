package ua.edu.duikt.logsage.project;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "log_projects", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
public class LogProject {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 80)
    private String name;
    @Column(nullable = false, length = 40)
    private String environment;
    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected LogProject() { }
    public LogProject(String name, String environment) {
        this.name = name.trim(); this.environment = environment.trim();
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEnvironment() { return environment; }
    public Instant getCreatedAt() { return createdAt; }
    public void rename(String name, String environment) { this.name=name; this.environment=environment; }
}
