package ua.edu.duikt.logsage.common;

import ua.edu.duikt.logsage.analysis.AnalysisService;
import ua.edu.duikt.logsage.project.ProjectService;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({ProjectService.ProjectNotFoundException.class, AnalysisService.ReportNotFoundException.class})
    ResponseEntity<Map<String,String>> notFound(RuntimeException e) { return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error",e.getMessage())); }
    @ExceptionHandler({ProjectService.DuplicateProjectException.class, AnalysisService.InvalidLogException.class,
            MethodArgumentNotValidException.class, ConstraintViolationException.class, MaxUploadSizeExceededException.class})
    ResponseEntity<Map<String,String>> badRequest(Exception e) {
        String message=e instanceof MethodArgumentNotValidException m ? m.getBindingResult().getFieldErrors().stream().findFirst().map(x->x.getField()+": "+x.getDefaultMessage()).orElse("Перевірте введені дані")
                : e instanceof MaxUploadSizeExceededException ? "Максимальний розмір файлу — 10 МБ" : e.getMessage();
        return ResponseEntity.badRequest().body(Map.of("error",message==null?"Перевірте введені дані":message));
    }
}
