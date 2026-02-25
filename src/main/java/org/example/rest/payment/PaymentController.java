
package org.example.rest.payment;

import jakarta.validation.Valid;
import org.example.rest.PagedResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDto> createPayment(
            @RequestParam Long userId,
            @Valid @RequestBody PaymentRequestDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPayment(userId, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDto> getPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<PaymentResponseDto> getPaymentByCode(@PathVariable String code) {
        return ResponseEntity.ok(paymentService.getByCode(code));
    }

    @GetMapping
    public ResponseEntity<PagedResponse<PaymentResponseDto>> listPayments(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long bookingId,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) PaymentMethod paymentMethod,
            @RequestParam(required = false) Boolean fraudFlag,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateTo,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(paymentService.list(
                userId, bookingId, status, paymentMethod, fraudFlag,
                dateFrom, dateTo, minAmount, maxAmount, pageable));
    }

    @GetMapping("/users/{userId}/history")
    public ResponseEntity<PagedResponse<PaymentResponseDto>> getUserPaymentHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(paymentService.getUserPaymentHistory(userId, pageable));
    }

    @PostMapping("/{paymentId}/simulate")
    public ResponseEntity<PaymentResponseDto> simulatePayment(
            @PathVariable Long paymentId,
            @RequestParam boolean success
    ) {
        return ResponseEntity.ok(paymentService.simulatePaymentResult(paymentId, success));
    }

    @PostMapping("/{paymentId}/flag-fraud")
    public ResponseEntity<Void> flagForFraud(@PathVariable Long paymentId) {
        paymentService.flagForFraudDetection(paymentId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/flagged")
    public ResponseEntity<java.util.List<PaymentResponseDto>> getFlaggedPayments(
            @RequestParam(required = false) PaymentStatus status
    ) {
        return ResponseEntity.ok(paymentService.getFlaggedPayments(status));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return PageRequest.of(page, size, sort);
    }
}