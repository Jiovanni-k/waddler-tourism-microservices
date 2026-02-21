package org.example.rest.payments;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class RefundMapper {

    public Refund toEntity(RefundRequestDto dto, Payment payment) {
        Refund refund = new Refund();
        refund.setPayment(payment);
        refund.setRefundCode("REF-" + LocalDateTime.now().getYear() + "-" + UUID.randomUUID().toString().substring(0,6).toUpperCase());
        refund.setRefundPercentage(dto.getRefundPercentage());
        refund.setReason(dto.getReason());
        refund.setAmount(payment.getAmount().multiply(dto.getRefundPercentage().divide(BigDecimal.valueOf(100))));
        return refund;
    }

    public RefundResponseDto toResponseDto(Refund refund) {
        RefundResponseDto dto = new RefundResponseDto();
        dto.setRefundId(refund.getRefundId());
        dto.setRefundCode(refund.getRefundCode());
        dto.setPaymentId(refund.getPayment().getPaymentId());
        dto.setAmount(refund.getAmount());
        dto.setCurrency(refund.getCurrency());
        dto.setRefundPercentage(refund.getRefundPercentage());
        dto.setReason(refund.getReason());
        dto.setStatus(refund.getStatus());
        dto.setProcessedAt(refund.getProcessedAt());
        dto.setCreatedAt(refund.getCreatedAt());
        dto.setUpdatedAt(refund.getUpdatedAt());
        return dto;
    }
}