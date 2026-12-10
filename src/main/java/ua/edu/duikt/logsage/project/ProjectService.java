package ua.edu.duikt.logsage.project;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProjectService {
    private final LogProjectRepository projects;
    public ProjectService(LogProjectRepository projects) { this.projects=projects; }

    @Transactional(readOnly=true)
    public List<ProjectResponse> list() { return projects.findAll().stream().map(ProjectResponse::from).toList(); }

    public ProjectResponse create(ProjectRequest request) {
        String name=request.name().trim();
        if (projects.findByNameIgnoreCase(name).isPresent()) throw new DuplicateProjectException(name);
        return ProjectResponse.from(projects.save(new LogProject(name, request.environment().trim())));
    }

    public ProjectResponse update(long id, ProjectRequest request) {
        LogProject p = projects.findById(id).orElseThrow(() -> new ProjectNotFoundException(id));
        String newName=request.name().trim();
        projects.findByNameIgnoreCase(newName).filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw new DuplicateProjectException(newName); });
        p.rename(newName, request.environment().trim());
        return ProjectResponse.from(p);
    }

    @Transactional(readOnly=true)
    public LogProject require(long id) { return projects.findById(id).orElseThrow(() -> new ProjectNotFoundException(id)); }

    public static class ProjectNotFoundException extends RuntimeException { public ProjectNotFoundException(long id){super("Проєкт з ID " + id + " не знайдено");} }
    public static class DuplicateProjectException extends RuntimeException { public DuplicateProjectException(String name){super("Проєкт з назвою «"+name+"» уже існує");} }
}
