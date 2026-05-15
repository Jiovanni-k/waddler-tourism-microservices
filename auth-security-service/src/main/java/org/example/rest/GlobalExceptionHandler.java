package org.example.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.example.rest.security.AuthException;
import org.example.rest.security.user.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiError> notFound(RuntimeException ex, HttpServletRequest request) { return build(HttpStatus.NOT_FOUND, ErrorMessages.NOT_FOUND, ex.getMessage(), request); }
    @ExceptionHandler({AuthException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> badRequest(RuntimeException ex, HttpServletRequest request) { return build(HttpStatus.BAD_REQUEST, ErrorMessages.BAD_REQUEST, ex.getMessage(), request); }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream().map(fe -> Map.of("field", fe.getField(), "message", fe.getDefaultMessage())).toList();
        return ResponseEntity.badRequest().body(Map.of("timestamp", Instant.now().toString(), "status", 400, "error", ErrorMessages.BAD_REQUEST, "path", request.getRequestURI(), "errors", errors));
    }
    private ResponseEntity<ApiError> build(HttpStatus status, String error, String message, HttpServletRequest request) { return ResponseEntity.status(status).body(new ApiError(Instant.now().toString(), status.value(), error, message, request.getRequestURI())); }
}
