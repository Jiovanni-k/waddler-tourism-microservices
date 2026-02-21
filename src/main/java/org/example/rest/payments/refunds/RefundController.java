package org.example.rest.payments.refunds;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;

@RestController
@RequestMapping("/refunds")
@RequiredArgsConstructor
public class RefundController {

    private final RefundService service;

    @PostMapping
    public RefundResponseDto createRefund(@Valid @RequestBody RefundRequestDto dto) {
        return service.createRefund(dto);
    }

    @GetMapping
    public Page<RefundResponseDto> getRefunds(
            @RequestParam(required = false) Long paymentId,
            @RequestParam(required = false) RefundStatus status,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            Pageable pageable
    ) {
        return service.getRefunds(paymentId, status, minAmount, maxAmount, pageable);
    }

    @GetMapping("/{refundId}")
    public RefundResponseDto getRefundById(@PathVariable Long refundId) {
        return service.getRefundById(refundId);
    }
}