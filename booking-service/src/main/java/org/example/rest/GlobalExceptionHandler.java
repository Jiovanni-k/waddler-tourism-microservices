package org.example.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.example.rest.booking.BookingAccessDeniedException;
import org.example.rest.booking.BookingConflictException;
import org.example.rest.booking.BookingForbiddenActionException;
import org.example.rest.booking.BookingNotFoundException;
import org.example.rest.booking.InvalidPriceRangeException;
import org.example.rest.cancellationpolicy.CancellationPolicyNotBelongToHotelException;
import org.example.rest.cancellationpolicy.CancellationPolicyNotFoundException;
import org.example.rest.cancellationpolicy.DuplicateCancellationPolicyException;
import org.example.rest.inventory.InventoryNotFoundException;
import org.example.rest.payment.DuplicatePaymentException;
import org.example.rest.payment.PaymentForbiddenActionException;
import org.example.rest.payment.PaymentNotFoundException;
import org.example.rest.payment.refund.RefundNotAllowedException;
import org.example.rest.payment.refund.RefundNotFoundException;
import org.example.rest.pricingrule.DuplicatePricingRuleException;
import org.example.rest.pricingrule.PricingRuleNotFoundException;
import org.example.rest.room.RoomNotBelongToHotelException;
import org.example.rest.room.RoomNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({
            BookingNotFoundException.class,
            RoomNotFoundException.class,
            PaymentNotFoundException.class,
            RefundNotFoundException.class,
            CancellationPolicyNotFoundException.class,
            InventoryNotFoundException.class,
            PricingRuleNotFoundException.class
    })
    public ResponseEntity<ApiError> handleNotFound(RuntimeException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ErrorMessages.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler({
            BookingForbiddenActionException.class,
            PaymentForbiddenActionException.class,
            RefundNotAllowedException.class,
            CancellationPolicyNotBelongToHotelException.class,
            RoomNotBelongToHotelException.class,
            IllegalArgumentException.class,
            IllegalStateException.class,
            InvalidPriceRangeException.class
    })
    public ResponseEntity<ApiError> handleBadRequest(RuntimeException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, ErrorMessages.BAD_REQUEST, ex.getMessage(), request);
    }

    @ExceptionHandler({
            BookingConflictException.class,
            DuplicatePaymentException.class,
            DuplicateCancellationPolicyException.class,
            DuplicatePricingRuleException.class
    })
    public ResponseEntity<ApiError> handleConflict(RuntimeException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ErrorMessages.CONFLICT, ex.getMessage(), request);
    }

    @ExceptionHandler({AccessDeniedException.class, BookingAccessDeniedException.class})
    public ResponseEntity<ApiError> handleAccessDenied(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, ErrorMessages.FORBIDDEN, ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> Map.of("field", fe.getField(), "message", fe.getDefaultMessage())).toList();
        return ResponseEntity.badRequest().body(Map.of(
                "timestamp", Instant.now().toString(),
                "status", 400,
                "error", ErrorMessages.BAD_REQUEST,
                "path", request.getRequestURI(),
                "errors", errors
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ErrorMessages.INTERNAL_SERVER_ERROR, ErrorMessages.SOMETHING_WENT_WRONG, request);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String error, String message, HttpServletRequest request) {
        return ResponseEntity.status(status).body(new ApiError(Instant.now().toString(), status.value(), error, message, request.getRequestURI()));
    }
}
