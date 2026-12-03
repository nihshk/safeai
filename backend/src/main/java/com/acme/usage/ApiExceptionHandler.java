package com.acme.usage;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,Object>> badRequest(IllegalArgumentException ex) { return response(HttpStatus.BAD_REQUEST, ex.getMessage()); }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String,Object>> internal(Exception ex) { return response(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred."); }
    private ResponseEntity<Map<String,Object>> response(HttpStatus status, String detail) {
        return ResponseEntity.status(status).contentType(MediaType.APPLICATION_PROBLEM_JSON).body(Map.of("type", "about:blank", "title", status.getReasonPhrase(), "status", status.value(), "detail", detail, "timestamp", Instant.now().toString()));
    }
}
