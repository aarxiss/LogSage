package ua.edu.duikt.logsage.project;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;
    public ProjectController(ProjectService service) { this.service=service; }
    @GetMapping public List<ProjectResponse> list() { return service.list(); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody ProjectRequest request) { return service.create(request); }
    @PutMapping("/{id}") public ProjectResponse update(@PathVariable long id, @Valid @RequestBody ProjectRequest request) { return service.update(id, request); }
}
