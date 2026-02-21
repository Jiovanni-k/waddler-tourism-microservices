package org.example.rest.payments.refunds;

import org.springframework.data.domain.*;
import java.math.BigDecimal;

public interface RefundService {

    RefundResponseDto createRefund(RefundRequestDto dto);

    Page<RefundResponseDto> getRefunds(Long paymentId, RefundStatus status, BigDecimal minAmount, BigDecimal maxAmount, Pageable pageable);

    RefundResponseDto getRefundById(Long refundId);
}