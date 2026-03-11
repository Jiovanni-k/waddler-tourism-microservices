package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    private final BookingRepository repository;
    private final BookingMapper mapper;

    @Override
    public BookingResponseDto create(BookingRequestDto dto) {
        Booking booking = mapper.toEntity(dto);
        Booking saved = repository.save(booking);
        log.info("Created booking id={} for hotelId={}", saved.getId(), saved.getHotelId());
        return mapper.toResponseDto(saved);
    }

    @Override
    public BookingResponseDto getById(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return mapper.toResponseDto(booking);
    }

    @Override
    public PagedResponse<BookingResponseDto> list(
            Long userId,
            BookingStatus status,
            Long hotelId,
            Double minPrice,
            Double maxPrice,
            CancellationPolicyName policyName,
            Pageable pageable) {

        Specification<Booking> spec = Specification
                .where(BookingSpecification.hasUserId(userId))
                .and(BookingSpecification.hasStatus(status))
                .and(BookingSpecification.hasHotelId(hotelId))
                .and(BookingSpecification.minPrice(minPrice))
                .and(BookingSpecification.maxPrice(maxPrice))
                .and(BookingSpecification.hasCancellationPolicyName(policyName));

        Page<Booking> page = repository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(mapper::toResponseDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public BookingResponseDto confirm(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        if (booking.getStatus() != BookingStatus.PENDING)
            throw new BookingForbiddenActionException("Only pending bookings can be confirmed");
        booking.setStatus(BookingStatus.CONFIRMED);
        log.info("Confirmed booking id={}", id);
        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public BookingResponseDto setPolicy(Long id, BookingPolicyRequestDto dto) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException(
                    "Cannot set a cancellation policy on a booking with status: " + booking.getStatus()
            );

        booking.setCancellationPolicyName(dto.getCancellationPolicyName());
        booking.setCancellationPolicyDescription(dto.getCancellationPolicyDescription());
        booking.setCancellationDaysBeforeCheckin(dto.getCancellationDaysBeforeCheckin());
        booking.setCancellationRefundPercentage(dto.getCancellationRefundPercentage());

        log.info("Set cancellation policy '{}' on booking id={}",
                dto.getCancellationPolicyName(), id);
        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public BookingResponseDto cancel(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException("Completed bookings cannot be cancelled");
        if (booking.getStatus() == BookingStatus.CANCELLED)
            throw new BookingForbiddenActionException("Booking is already cancelled");

        // ── Smart refund calculation ──────────────────────────────────────────
        if (booking.getCancellationPolicyName() != null
                && booking.getCancellationDaysBeforeCheckin() != null
                && booking.getCancellationRefundPercentage() != null
                && booking.getCheckInDate() != null
                && booking.getTotalPrice() != null) {

            long daysUntilCheckIn = ChronoUnit.DAYS.between(LocalDate.now(), booking.getCheckInDate());

            if (daysUntilCheckIn >= booking.getCancellationDaysBeforeCheckin()) {
                BigDecimal refund = BigDecimal.valueOf(booking.getTotalPrice())
                        .multiply(booking.getCancellationRefundPercentage())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                booking.setRefundAmount(refund);
                log.info("Booking id={} cancelled with refund={}", id, refund);
            } else {
                booking.setRefundAmount(BigDecimal.ZERO);
                log.info("Booking id={} cancelled past deadline — no refund", id);
            }
        } else {
            // no policy set — cancel with no refund
            booking.setRefundAmount(BigDecimal.ZERO);
            log.info("Booking id={} cancelled with no policy — refundAmount=0", id);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public BookingResponseDto update(Long id, BookingRequestDto dto) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException(
                    "Cannot update a booking with status: " + booking.getStatus()
            );

        booking.setHotelId(dto.getHotelId());
        booking.setRoomTypeId(dto.getRoomTypeId());
        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(dto.getTotalPrice());
        // cancellation policy is intentionally not updated here — admin sets it separately via PATCH /bookings/{id}/policy

        log.info("Updated booking id={}", id);
        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id))
            throw new BookingNotFoundException(id);
        repository.deleteById(id);
        log.info("Deleted booking id={}", id);
    }
}