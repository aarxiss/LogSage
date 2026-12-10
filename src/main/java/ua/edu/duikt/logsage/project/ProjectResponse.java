package ua.edu.duikt.logsage.project;

import java.time.Instant;

public record ProjectResponse(Long id, String name, String environment, Instant createdAt) {
    public static ProjectResponse from(LogProject p) { return new ProjectResponse(p.getId(), p.getName(), p.getEnvironment(), p.getCreatedAt()); }
}
