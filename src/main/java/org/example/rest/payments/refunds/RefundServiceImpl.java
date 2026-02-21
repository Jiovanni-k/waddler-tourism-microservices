package org.example.rest.payments.refunds;

import lombok.RequiredArgsConstructor;
import org.example.rest.payments.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final RefundMapper refundMapper;

    @Override
    public RefundResponseDto createRefund(RefundRequestDto dto) {
        Payment payment = paymentRepository.findById(dto.getPaymentId())
                .orElseThrow(() -> new PaymentNotFoundException(dto.getPaymentId()));

        if(payment.getPaymentStatus() != PaymentStatus.SUCCEEDED)
            throw new PaymentForbiddenActionException("Cannot refund non-succeeded payments");

        Refund refund = refundMapper.toEntity(dto, payment);
        refund.setStatus(RefundStatus.PENDING);

        return refundMapper.toResponseDto(refundRepository.save(refund));
    }

    @Override
    public Page<RefundResponseDto> getRefunds(Long paymentId, RefundStatus status, BigDecimal minAmount, BigDecimal maxAmount, Pageable pageable) {
        Specification<Refund> spec = Specification
                .where(RefundSpecifications.hasPaymentId(paymentId))
                .and(RefundSpecifications.hasStatus(status))
                .and(RefundSpecifications.minAmount(minAmount))
                .and(RefundSpecifications.maxAmount(maxAmount));

        return refundRepository.findAll(spec, pageable).map(refundMapper::toResponseDto);
    }

    @Override
    public RefundResponseDto getRefundById(Long refundId) {
        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new RefundNotFoundException(refundId));
        return refundMapper.toResponseDto(refund);
    }
}