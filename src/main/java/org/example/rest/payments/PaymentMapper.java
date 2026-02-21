package org.example.rest.payments;

import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class PaymentMapper {

    public Payment toEntity(PaymentRequestDto dto) {
        Payment payment = new Payment();
        payment.setUserId(dto.getUserId());
        payment.setRelatedType(dto.getRelatedType());
        payment.setRelatedId(dto.getRelatedId());
        payment.setAmount(dto.getAmount());
        payment.setPaymentMethod(dto.getPaymentMethod());
        payment.setPaymentCode("PAY-" + LocalDateTime.now().getYear() + "-" + UUID.randomUUID().toString().substring(0,6).toUpperCase());
        if(dto.getSplitBetweenUsers() != null)
            payment.setSplitBetweenUsers(dto.getSplitBetweenUsers().toString());
        return payment;
    }

    public PaymentResponseDto toResponseDto(Payment payment) {
        PaymentResponseDto dto = new PaymentResponseDto();
        dto.setPaymentId(payment.getPaymentId());
        dto.setPaymentCode(payment.getPaymentCode());
        dto.setUserId(payment.getUserId());
        dto.setRelatedType(payment.getRelatedType());
        dto.setRelatedId(payment.getRelatedId());
        dto.setAmount(payment.getAmount());
        dto.setCurrency(payment.getCurrency());
        dto.setPaymentMethod(payment.getPaymentMethod());
        dto.setPaymentStatus(payment.getPaymentStatus());
        dto.setTransactionId(payment.getTransactionId());
        dto.setSplitBetweenUsers(payment.getSplitBetweenUsers());
        dto.setFraudDetectionFlag(payment.getFraudDetectionFlag());
        dto.setProcessedAt(payment.getProcessedAt());
        dto.setFailedAt(payment.getFailedAt());
        dto.setFailureReason(payment.getFailureReason());
        dto.setCreatedAt(payment.getCreatedAt());
        dto.setUpdatedAt(payment.getUpdatedAt());
        return dto;
    }
}