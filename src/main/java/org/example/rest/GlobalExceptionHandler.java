package org.example.rest;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.example.rest.events.EventForbiddenActionException;
import org.example.rest.events.EventNotFoundException;
import org.example.rest.events.EventReservationNotFoundException;

import org.example.rest.reviews.AlreadyReviewedException;
import org.example.rest.reviews.ReviewNotFoundException;
import org.example.rest.reviews.ReviewNotAllowedException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // -------- 404 Not Found (Event)
    @ExceptionHandler(EventNotFoundException.class)
    public ResponseEntity<ApiError> handleEventNotFound(
            EventNotFoundException ex,
            HttpServletRequest request
    ) {
        logger.warn("Event not found at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    // -------- 404 Not Found (Reservation)
    @ExceptionHandler(EventReservationNotFoundException.class)
    public ResponseEntity<ApiError> handleReservationNotFound(
            EventReservationNotFoundException ex,
            HttpServletRequest request
    ) {
        logger.warn("Reservation not found at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    // -------- 404 Not Found (Review)
    @ExceptionHandler(ReviewNotFoundException.class)
    public ResponseEntity<ApiError> handleReviewNotFound(
            ReviewNotFoundException ex,
            HttpServletRequest request
    ) {
        logger.warn("Review not found at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request);
    }

    // -------- 403 Forbidden (Event)
    @ExceptionHandler(EventForbiddenActionException.class)
    public ResponseEntity<ApiError> handleForbidden(
            EventForbiddenActionException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), request);
    }

    // -------- 403 Forbidden (Review)
    @ExceptionHandler(ReviewNotAllowedException.class)
    public ResponseEntity<ApiError> handleReviewNotAllowed(
            ReviewNotAllowedException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), request);
    }

    // -------- 409 Conflict (Already Reviewed)
    @ExceptionHandler(AlreadyReviewedException.class)
    public ResponseEntity<ApiError> handleAlreadyReviewed(
            AlreadyReviewedException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.CONFLICT, "Conflict", ex.getMessage(), request);
    }

    // -------- 400 Validation (@Valid failures)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        List<Map<String, String>> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> Map.of(
                        "field",   fe.getField(),
                        "message", fe.getDefaultMessage()
                ))
                .toList();

        Map<String, Object> body = Map.of(
                "timestamp", Instant.now().toString(),
                "status",    400,
                "error",     "Bad Request",
                "path",      request.getRequestURI(),
                "errors",    errors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // -------- 400 Bad Request (malformed JSON or wrong field format e.g. wrong date format)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        logger.warn("Malformed request at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, "Bad Request",
                "Malformed JSON or invalid field format: " + ex.getMostSpecificCause().getMessage(), request);
    }

    // -------- 400 Bad Request (IllegalArgumentException)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request);
    }

    // -------- 500 Generic fallback
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(
            Exception ex,
            HttpServletRequest request
    ) {
        logger.error("Internal server error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        // TODO: in production replace ex.getMessage() with "Something went wrong" to avoid leaking internals
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", ex.getMessage(), request);
    }

    // ── Private helper — avoids repeating new ApiError(...) everywhere ────────

    private ResponseEntity<ApiError> build(HttpStatus status, String error, String message, HttpServletRequest request) {
        ApiError body = new ApiError(
                Instant.now().toString(),
                status.value(),
                error,
                message,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }
}