package ua.edu.duikt.logsage.analysis;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class AnalysisController {
    private final AnalysisService service;
    public AnalysisController(AnalysisService service) { this.service=service; }
    @PostMapping(value="/projects/{projectId}/analyses", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse analyze(@PathVariable long projectId, @RequestPart("file") MultipartFile file) { return service.analyze(projectId,file); }
    @GetMapping("/projects/{projectId}/analyses") public List<ReportResponse> history(@PathVariable long projectId) { return service.history(projectId); }
    @GetMapping("/analyses/{id}") public ReportResponse get(@PathVariable long id) { return service.get(id); }
    @GetMapping(value="/analyses/{id}/export", produces="text/markdown;charset=UTF-8")
    public ResponseEntity<String> export(@PathVariable long id) {
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=logsage-report-"+id+".md").body(service.markdown(id));
    }
}
