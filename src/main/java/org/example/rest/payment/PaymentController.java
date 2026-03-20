package org.example.rest.payment;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Validated
public class PaymentController {

    private final PaymentService paymentService;

    // guest creates a payment for their booking — mock gateway decides success/failure automatically
    @PreAuthorize("hasAuthority('CREATE_PAYMENT')")
    @PostMapping
    public ResponseEntity<PaymentResponseDto> createPayment(
            @RequestParam Long userId,
            @Valid @RequestBody PaymentRequestDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPayment(userId, dto));
    }

    @PreAuthorize("hasAuthority('VIEW_PAYMENT')")
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDto> getPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @PreAuthorize("hasAuthority('VIEW_PAYMENT')")
    @GetMapping("/code/{code}")
    public ResponseEntity<PaymentResponseDto> getPaymentByCode(@PathVariable String code) {
        return ResponseEntity.ok(paymentService.getByCode(code));
    }

    @PreAuthorize("hasAuthority('VIEW_PAYMENT')")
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

    @PreAuthorize("hasAuthority('VIEW_PAYMENT')")
    @GetMapping("/users/{userId}/history")
    public ResponseEntity<PagedResponse<PaymentResponseDto>> getUserPaymentHistory(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(paymentService.getUserPaymentHistory(userId, pageable));
    }

    // manager/admin only — flag a payment for fraud review
    @PreAuthorize("hasAuthority('MANAGE_PAYMENT')")
    @PostMapping("/{paymentId}/flag-fraud")
    public ResponseEntity<Void> flagForFraud(@PathVariable Long paymentId) {
        paymentService.flagForFraudDetection(paymentId);
        return ResponseEntity.ok().build();
    }

    // manager/admin only — view all flagged payments
    @PreAuthorize("hasAuthority('MANAGE_PAYMENT')")
    @GetMapping("/flagged")
    public ResponseEntity<List<PaymentResponseDto>> getFlaggedPayments(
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