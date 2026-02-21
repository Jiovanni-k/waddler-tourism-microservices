package org.example.rest.payments;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping
    public PaymentResponseDto createPayment(@Valid @RequestBody PaymentRequestDto dto) {
        return service.createPayment(dto);
    }

    @PostMapping("/{paymentId}/refund")
    public PaymentResponseDto refundPayment(@PathVariable Long paymentId, @RequestParam(required = false) String reason) {
        return service.refundPayment(paymentId, reason);
    }

    @GetMapping("/me")
    public Page<PaymentResponseDto> getUserPayments(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) PaymentStatus status,
            @RequestParam(required = false) PaymentMethod method,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            Pageable pageable
    ) {
        return service.getPayments(userId, status, method, minAmount, maxAmount, pageable);
    }

    @GetMapping("/{paymentId}")
    public PaymentResponseDto getPaymentById(@PathVariable Long paymentId) {
        return service.getPaymentById(paymentId);
    }
}