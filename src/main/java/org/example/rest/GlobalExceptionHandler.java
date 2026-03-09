package org.example.rest;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.example.rest.booking.BookingForbiddenActionException;
import org.example.rest.booking.BookingNotFoundException;
import org.example.rest.event.EventForbiddenActionException;
import org.example.rest.event.EventNotFoundException;
import org.example.rest.event.EventReservationNotFoundException;

import org.example.rest.hotel.HotelNotFoundException;
import org.example.rest.review.AlreadyReviewedException;
import org.example.rest.review.ReviewNotFoundException;
import org.example.rest.review.ReviewNotAllowedException;

import org.example.rest.tablereservation.TableReservationForbiddenActionException;
import org.example.rest.tablereservation.TableReservationNotFoundException;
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

    // ── 404 Not Found ─────────────────────────────────────────────────────────

    @ExceptionHandler({
            EventNotFoundException.class,
            EventReservationNotFoundException.class,
            ReviewNotFoundException.class
    })
    public ResponseEntity<ApiError> handleNotFound(RuntimeException ex, HttpServletRequest request) {
        logger.warn("Not found at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ErrorMessages.NOT_FOUND, ex.getMessage(), request);
    }

    // ── 403 Forbidden ─────────────────────────────────────────────────────────

    @ExceptionHandler({
            EventForbiddenActionException.class,
            ReviewNotAllowedException.class
    })
    public ResponseEntity<ApiError> handleForbidden(RuntimeException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, ErrorMessages.FORBIDDEN, ex.getMessage(), request);
    }

    // ── 409 Conflict ──────────────────────────────────────────────────────────

    @ExceptionHandler(AlreadyReviewedException.class)
    public ResponseEntity<ApiError> handleConflict(RuntimeException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorMessages.CONFLICT, ex.getMessage(), request);
    }

    // ── 400 Validation (@Valid failures) ──────────────────────────────────────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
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
                "error",     ErrorMessages.BAD_REQUEST,
                "path",      request.getRequestURI(),
                "errors",    errors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    // ── 400 Malformed JSON or wrong field format (e.g. wrong date format) ─────

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        logger.warn("Malformed request at {}: {}", request.getRequestURI(), ex.getMessage());
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.BAD_REQUEST,
                ErrorMessages.MALFORMED_JSON + ex.getMostSpecificCause().getMessage(), request);
    }

    // ── 400 Bad Request ───────────────────────────────────────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.BAD_REQUEST, ex.getMessage(), request);
    }

    // ── 500 Generic fallback ──────────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        logger.error("Internal server error at {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        // TODO: in production replace ex.getMessage() with ErrorMessages.SOMETHING_WENT_WRONG
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessages.INTERNAL_SERVER_ERROR, ex.getMessage(), request);
    }

    // ── Private helper ────────────────────────────────────────────────────────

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

    @ExceptionHandler(BookingNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(BookingNotFoundException ex, HttpServletRequest request) {
        ApiError error = new ApiError(
                LocalDateTime.now().toString(),
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(BookingForbiddenActionException.class)
    public ResponseEntity<ApiError> handleForbidden(BookingForbiddenActionException ex, HttpServletRequest request) {
        ApiError error = new ApiError(
                LocalDateTime.now().toString(),
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                ex.getMessage(),
                request.getRequestURI()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(TableReservationNotFoundException.class)
    public ResponseEntity<ApiError> handleTableReservationNotFound(TableReservationNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorMessages.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(TableReservationForbiddenActionException.class)
    public ResponseEntity<ApiError> handleTableReservationForbidden(TableReservationForbiddenActionException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler(HotelNotFoundException.class)
    public ResponseEntity<ApiError> handleHotelNotFound(HotelNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorMessages.NOT_FOUND, ex.getMessage(), request);
    }


}