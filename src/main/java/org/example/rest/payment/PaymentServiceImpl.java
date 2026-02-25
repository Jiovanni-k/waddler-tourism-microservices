// PaymentServiceImpl.java - SIMPLE VERSION (no Pattern, no Matcher, no regex)
package org.example.rest.payment;

import org.example.rest.PagedResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);
    private static final Random RANDOM = new Random();

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              PaymentMapper paymentMapper) {
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
    }

    @Override
    @Transactional
    public PaymentResponseDto createPayment(Long userId, PaymentRequestDto request) {
        // Simple validation for split payment
        if (request.getPaymentMethod() == PaymentMethod.SPLIT) {
            if (request.getSplitBetweenUsers() == null || request.getSplitBetweenUsers().trim().isEmpty()) {
                throw new IllegalArgumentException("Split payment information is required when payment method is SPLIT. Format: [{\"userId\": 1, \"amount\": 50.00}, {\"userId\": 2, \"amount\": 50.00}]");
            }
            // Just check it starts with [ and ends with ]
            String json = request.getSplitBetweenUsers().trim();
            if (!json.startsWith("[") || !json.endsWith("]")) {
                throw new IllegalArgumentException("Invalid split payment format. Must be a JSON array starting with [ and ending with ]");
            }
        }

        String paymentCode = generatePaymentCode();
        Payment payment = paymentMapper.toEntity(request, userId, paymentCode);

        payment = paymentRepository.save(payment);
        payment = simulatePaymentProcessing(payment);

        log.info("Created payment id={} code={} for userId={}", payment.getId(), paymentCode, userId);
        return paymentMapper.toDto(payment);
    }

    @Override
    @Transactional
    public PaymentResponseDto simulatePaymentResult(Long paymentId, boolean success) {
        Payment payment = findOrThrow(paymentId);

        if (payment.getPaymentStatus() != PaymentStatus.PENDING &&
                payment.getPaymentStatus() != PaymentStatus.PROCESSING) {
            throw new PaymentForbiddenActionException("Cannot simulate result for payment in status: " + payment.getPaymentStatus());
        }

        if (success) {
            payment.setPaymentStatus(PaymentStatus.SUCCEEDED);
            payment.setProcessedAt(LocalDateTime.now());
            payment.setTransactionId(generateTransactionId());
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailedAt(LocalDateTime.now());
            payment.setFailureReason("Simulated payment failure");
        }

        payment = paymentRepository.save(payment);
        log.info("Simulated payment result id={} success={}", paymentId, success);
        return paymentMapper.toDto(payment);
    }

    private Payment simulatePaymentProcessing(Payment payment) {
        payment.setPaymentIntentId(generatePaymentIntentId());
        payment.setPaymentStatus(PaymentStatus.PROCESSING);

        if (RANDOM.nextDouble() > 0.1) {
            payment.setPaymentStatus(PaymentStatus.SUCCEEDED);
            payment.setProcessedAt(LocalDateTime.now());
            payment.setTransactionId(generateTransactionId());
        } else {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setFailedAt(LocalDateTime.now());
            payment.setFailureReason("Card declined by issuer");
        }

        return paymentRepository.save(payment);
    }

    @Override
    public PaymentResponseDto getById(Long paymentId) {
        return paymentMapper.toDto(findOrThrow(paymentId));
    }

    @Override
    public PaymentResponseDto getByCode(String paymentCode) {
        Payment payment = paymentRepository.findByPaymentCode(paymentCode)
                .orElseThrow(() -> new PaymentNotFoundException(null));
        return paymentMapper.toDto(payment);
    }

    @Override
    public PagedResponse<PaymentResponseDto> list(
            Long userId,
            Long bookingId,
            PaymentStatus status,
            PaymentMethod paymentMethod,
            Boolean fraudFlag,
            LocalDateTime dateFrom,
            LocalDateTime dateTo,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            Pageable pageable) {

        Specification<Payment> spec = Specification
                .where(PaymentSpecifications.hasUserId(userId))
                .and(PaymentSpecifications.hasBookingId(bookingId))
                .and(PaymentSpecifications.hasStatus(status))
                .and(PaymentSpecifications.hasPaymentMethod(paymentMethod))
                .and(PaymentSpecifications.isFlagged(fraudFlag))
                .and(PaymentSpecifications.createdAfter(dateFrom))
                .and(PaymentSpecifications.createdBefore(dateTo))
                .and(PaymentSpecifications.minAmount(minAmount))
                .and(PaymentSpecifications.maxAmount(maxAmount));

        Page<Payment> page = paymentRepository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(paymentMapper::toDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public PagedResponse<PaymentResponseDto> getUserPaymentHistory(Long userId, Pageable pageable) {
        Page<Payment> page = paymentRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);

        return new PagedResponse<>(
                page.map(paymentMapper::toDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    @Transactional
    public void flagForFraudDetection(Long paymentId) {
        Payment payment = findOrThrow(paymentId);
        payment.setFraudDetectionFlag(true);
        paymentRepository.save(payment);
        log.warn("Payment flagged for fraud detection: id={}", paymentId);
    }

    @Override
    public List<PaymentResponseDto> getFlaggedPayments(PaymentStatus status) {
        List<Payment> flagged = paymentRepository.findByFraudDetectionFlag(true);

        if (status != null) {
            flagged = flagged.stream()
                    .filter(p -> p.getPaymentStatus() == status)
                    .collect(Collectors.toList());
        }

        return flagged.stream()
                .map(paymentMapper::toDto)
                .collect(Collectors.toList());
    }

    private Payment findOrThrow(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new PaymentNotFoundException(paymentId));
    }

    private String generatePaymentCode() {
        String year = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String random = String.format("%06d", RANDOM.nextInt(1000000));
        return "PAY-" + year + "-" + random;
    }

    private String generateTransactionId() {
        return "TXN-" + String.format("%08d", RANDOM.nextInt(100000000));
    }

    private String generatePaymentIntentId() {
        return "PI_" + String.format("%012d", RANDOM.nextInt(1000000000));
    }
}