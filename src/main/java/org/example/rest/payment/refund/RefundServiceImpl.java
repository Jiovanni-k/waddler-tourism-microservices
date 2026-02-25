
package org.example.rest.payment.refund;

import org.example.rest.PagedResponse;
import org.example.rest.payment.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class RefundServiceImpl implements RefundService {

    private static final Logger log = LoggerFactory.getLogger(RefundServiceImpl.class);
    private static final Random RANDOM = new Random();

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final RefundMapper refundMapper;
    private final PaymentMapper paymentMapper;

    public RefundServiceImpl(RefundRepository refundRepository,
                             PaymentRepository paymentRepository,
                             RefundMapper refundMapper,
                             PaymentMapper paymentMapper) {
        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.refundMapper = refundMapper;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional
    public RefundResponseDto createRefund(Long requestedByUserId, RefundRequestDto request) {
        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> new PaymentNotFoundException(request.getPaymentId()));

        if (payment.getPaymentStatus() != PaymentStatus.SUCCEEDED &&
                payment.getPaymentStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new PaymentForbiddenActionException(
                    "Payment cannot be refunded. Current status: " + payment.getPaymentStatus());
        }

        BigDecimal alreadyRefunded = refundRepository.findByPaymentId(payment.getId()).stream()
                .filter(r -> r.getStatus() == RefundStatus.COMPLETED)
                .map(Refund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal availableForRefund = payment.getAmount().subtract(alreadyRefunded);

        if (request.getAmount().compareTo(availableForRefund) > 0) {
            throw new IllegalArgumentException(
                    String.format("Refund amount (%.2f) exceeds available amount (%.2f)",
                            request.getAmount(), availableForRefund));
        }

        BigDecimal percentage = request.getAmount()
                .multiply(new BigDecimal("100"))
                .divide(payment.getAmount(), 2, RoundingMode.HALF_UP);

        String refundCode = generateRefundCode();
        Refund refund = refundMapper.toEntity(request, payment.getId(), refundCode, percentage);
        refund.setCurrency(payment.getCurrency());

        refund.setStatus(RefundStatus.COMPLETED);
        refund.setProcessedAt(LocalDateTime.now());

        refund = refundRepository.save(refund);

        BigDecimal totalRefunded = alreadyRefunded.add(request.getAmount());
        if (totalRefunded.compareTo(payment.getAmount()) >= 0) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
        } else {
            payment.setPaymentStatus(PaymentStatus.PARTIALLY_REFUNDED);
        }
        paymentRepository.save(payment);

        log.info("Created refund id={} code={} for paymentId={}", refund.getId(), refundCode, payment.getId());
        return refundMapper.toDto(refund);
    }

    @Override
    public RefundResponseDto getById(Long refundId) {
        return refundMapper.toDto(findOrThrow(refundId));
    }

    @Override
    public RefundResponseDto getByCode(String refundCode) {
        Refund refund = refundRepository.findByRefundCode(refundCode)
                .orElseThrow(() -> new RefundNotFoundException(null));
        return refundMapper.toDto(refund);
    }

    @Override
    public PagedResponse<RefundResponseDto> list(
            Long paymentId,
            RefundStatus status,
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable) {

        Specification<Refund> spec = Specification
                .where(RefundSpecifications.hasPaymentId(paymentId))
                .and(RefundSpecifications.hasStatus(status))
                .and(RefundSpecifications.createdAfter(dateFrom))
                .and(RefundSpecifications.createdBefore(dateTo))
                .and(RefundSpecifications.minAmount(minAmount))
                .and(RefundSpecifications.maxAmount(maxAmount));

        Page<Refund> page = refundRepository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(refundMapper::toDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public List<RefundResponseDto> getRefundsByPayment(Long paymentId) {
        return refundRepository.findByPaymentId(paymentId).stream()
                .map(refundMapper::toDto)
                .collect(Collectors.toList());
    }

    private Refund findOrThrow(Long refundId) {
        return refundRepository.findById(refundId)
                .orElseThrow(() -> new RefundNotFoundException(refundId));
    }

    private String generateRefundCode() {
        String year = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String random = String.format("%06d", RANDOM.nextInt(1000000));
        return "REF-" + year + "-" + random;
    }
}