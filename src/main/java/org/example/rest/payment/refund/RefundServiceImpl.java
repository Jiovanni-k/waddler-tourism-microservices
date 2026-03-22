package org.example.rest.payment.refund;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.booking.Booking;
import org.example.rest.booking.BookingStatus;
import org.example.rest.payment.*;
import org.example.rest.security.SecurityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RefundServiceImpl implements RefundService {

    private static final Logger log = LoggerFactory.getLogger(RefundServiceImpl.class);
    private static final Random RANDOM = new Random();

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final RefundMapper refundMapper;

    @Override
    @Transactional
    public RefundResponseDto createRefund(RefundRequestDto request) {
        // resolve the authenticated user from the JWT — never trust the client to send this
        Long requestedByUserId = SecurityUtil.getCurrentUserId();
        if (requestedByUserId == null)
            throw new IllegalArgumentException("Could not resolve authenticated user");

        // fetch the payment
        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> new PaymentNotFoundException(request.getPaymentId()));

        // payment must be SUCCEEDED or PARTIALLY_REFUNDED to allow refund
        if (payment.getPaymentStatus() != PaymentStatus.SUCCEEDED &&
                payment.getPaymentStatus() != PaymentStatus.PARTIALLY_REFUNDED) {
            throw new RefundNotAllowedException(
                    "Payment cannot be refunded. Current status: " + payment.getPaymentStatus());
        }

        // get the booking from the payment
        Booking booking = payment.getBooking();

        // booking must be CANCELLED to allow refund
        if (booking.getStatus() != BookingStatus.CANCELLED) {
            throw new RefundNotAllowedException(
                    "Refund is only allowed for cancelled bookings. Booking status: " + booking.getStatus());
        }

        // ── Calculate refund amount from booking's cancellation policy snapshot ──
        // Read the policy terms that were locked in at booking creation time.
        // This is the correct amount regardless of what the hotel's current policy is.
        BigDecimal refundAmount;
        BigDecimal refundPercentage;

        if (booking.getCancellationPolicyName() != null
                && booking.getCancellationDaysBeforeCheckin() != null
                && booking.getCancellationRefundPercentage() != null
                && booking.getCheckInDate() != null
                && booking.getTotalPrice() != null) {

            // check if cancellation was done within the allowed window
            long daysUntilCheckIn = ChronoUnit.DAYS.between(
                    LocalDate.now(), booking.getCheckInDate());

            if (daysUntilCheckIn >= booking.getCancellationDaysBeforeCheckin()) {
                // within the refund window — apply the refund percentage
                refundPercentage = booking.getCancellationRefundPercentage();
                refundAmount = BigDecimal.valueOf(booking.getTotalPrice())
                        .multiply(refundPercentage)
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                log.info("Refund eligible — {}% of {} = {}",
                        refundPercentage, booking.getTotalPrice(), refundAmount);
            } else {
                // outside the refund window — no refund
                throw new RefundNotAllowedException(
                        "Cancellation deadline has passed. Policy: " +
                                booking.getCancellationPolicyName().getDisplayName() +
                                " requires cancellation at least " +
                                booking.getCancellationDaysBeforeCheckin() +
                                " days before check-in. Days remaining: " + daysUntilCheckIn);
            }
        } else {
            // no policy on the booking — no refund
            throw new RefundNotAllowedException(
                    "This booking has no cancellation policy. No refund is applicable.");
        }

        // check if refund amount exceeds what has already been refunded
        BigDecimal alreadyRefunded = refundRepository.findByPaymentId(payment.getId()).stream()
                .filter(r -> r.getStatus() == RefundStatus.COMPLETED)
                .map(Refund::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal availableForRefund = payment.getAmount().subtract(alreadyRefunded);

        if (refundAmount.compareTo(availableForRefund) > 0) {
            refundAmount = availableForRefund; // cap at available amount
        }

        if (refundAmount.compareTo(BigDecimal.ZERO) == 0) {
            throw new RefundNotAllowedException("No refundable amount remaining for this payment.");
        }

        // create and save the refund
        String refundCode = generateRefundCode();
        Refund refund = refundMapper.toEntity(request, payment.getId(), refundCode, refundPercentage);
        refund.setAmount(refundAmount);
        refund.setCurrency(payment.getCurrency());
        refund.setStatus(RefundStatus.COMPLETED);
        refund.setProcessedAt(LocalDateTime.now());
        refund = refundRepository.save(refund);

        // update payment status
        BigDecimal totalRefunded = alreadyRefunded.add(refundAmount);
        if (totalRefunded.compareTo(payment.getAmount()) >= 0) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
        } else {
            payment.setPaymentStatus(PaymentStatus.PARTIALLY_REFUNDED);
        }
        paymentRepository.save(payment);

        log.info("Created refund id={} code={} amount={} for paymentId={} requestedBy={}",
                refund.getId(), refundCode, refundAmount, payment.getId(), requestedByUserId);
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