package org.example.rest.payments;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repository;
    private final PaymentMapper mapper;

    @Override
    public PaymentResponseDto createPayment(PaymentRequestDto dto) {
        Payment payment = mapper.toEntity(dto);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        return mapper.toResponseDto(repository.save(payment));
    }

    @Override
    public PaymentResponseDto refundPayment(Long paymentId, String reason) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));

        if(payment.getPaymentStatus() != PaymentStatus.SUCCEEDED)
            throw new PaymentForbiddenActionException("Only succeeded payments can be refunded");

        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        payment.setFailureReason(reason);
        payment.setProcessedAt(java.time.LocalDateTime.now());

        return mapper.toResponseDto(repository.save(payment));
    }

    @Override
    public Page<PaymentResponseDto> getPayments(Long userId, PaymentStatus status, PaymentMethod method, BigDecimal minAmount, BigDecimal maxAmount, Pageable pageable) {
        Specification<Payment> spec = Specification
                .where(PaymentSpecifications.hasUserId(userId))
                .and(PaymentSpecifications.hasStatus(status))
                .and(PaymentSpecifications.hasPaymentMethod(method))
                .and(PaymentSpecifications.minAmount(minAmount))
                .and(PaymentSpecifications.maxAmount(maxAmount));
        return repository.findAll(spec, pageable).map(mapper::toResponseDto);
    }

    @Override
    public PaymentResponseDto getPaymentById(Long paymentId) {
        Payment payment = repository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
        return mapper.toResponseDto(payment);
    }
}