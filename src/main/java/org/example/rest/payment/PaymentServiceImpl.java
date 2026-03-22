package org.example.rest.payment;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.booking.Booking;
import org.example.rest.booking.BookingNotFoundException;
import org.example.rest.booking.BookingRepository;
import org.example.rest.booking.BookingStatus;
import org.example.rest.security.SecurityUtil;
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

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);
    private static final Random RANDOM = new Random();

    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;
    private final BookingRepository bookingRepository;

    @Override
    @Transactional
    public PaymentResponseDto createPayment(PaymentRequestDto request) {
        // resolve the authenticated user from the JWT — never trust the client to send this
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null)
            throw new IllegalArgumentException("Could not resolve authenticated user");

        // fetch the booking
        Booking booking = bookingRepository.findById(request.getBookingId())
                .orElseThrow(() -> new BookingNotFoundException(request.getBookingId()));

        // prevent duplicate payment — no successful payment should already exist
        boolean alreadyPaid = paymentRepository.existsByBooking_IdAndPaymentStatusIn(
                booking.getId(), List.of(PaymentStatus.SUCCEEDED));
        if (alreadyPaid)
            throw new DuplicatePaymentException(booking.getId());

        // validate split payment
        if (request.getPaymentMethod() == PaymentMethod.SPLIT) {
            if (request.getSplitBetweenUsers() == null || request.getSplitBetweenUsers().trim().isEmpty())
                throw new IllegalArgumentException(
                        "Split payment info is required when method is SPLIT. " +
                                "Format: [{\"userId\": 1, \"amount\": 50.00}, {\"userId\": 2, \"amount\": 50.00}]");

            String json = request.getSplitBetweenUsers().trim();
            if (!json.startsWith("[") || !json.endsWith("]"))
                throw new IllegalArgumentException("Split payment must be a JSON array starting with [ and ending with ]");
        }

        String paymentCode = generatePaymentCode();
        Payment payment = paymentMapper.toEntity(request, userId, paymentCode, booking);
        payment = paymentRepository.save(payment);

        // ── Mock gateway simulation ───────────────────────────────────────────
        // Simulates 90% success, 10% failure — hidden from the guest
        payment = simulateMockGateway(payment);

        // ── Auto-confirm booking if payment succeeded ─────────────────────────
        if (payment.getPaymentStatus() == PaymentStatus.SUCCEEDED) {
            booking.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(booking);
            log.info("Booking id={} auto-confirmed after successful payment", booking.getId());
        }

        log.info("Created payment id={} code={} status={} for bookingId={} userId={}",
                payment.getId(), paymentCode, payment.getPaymentStatus(), booking.getId(), userId);
        return paymentMapper.toDto(payment);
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
        Page<Payment> page = paymentRepository.findByUserId(userId, pageable);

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
    public PagedResponse<PaymentResponseDto> getFlaggedPayments(PaymentStatus status, Pageable pageable) {
        Specification<Payment> spec = Specification
                .where(PaymentSpecifications.isFlagged(true))
                .and(PaymentSpecifications.hasStatus(status));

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

    // ── Private helpers ───────────────────────────────────────────────────────

    private Payment simulateMockGateway(Payment payment) {
        payment.setPaymentIntentId(generatePaymentIntentId());
        payment.setPaymentStatus(PaymentStatus.PROCESSING);

        // 90% success, 10% failure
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