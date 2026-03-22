package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.cancellationpolicy.CancellationPolicyRepository;
import org.example.rest.notification.EmailService;
import org.example.rest.room.Room;
import org.example.rest.room.RoomRepository;
import org.example.rest.security.SecurityUtil;
import org.example.rest.security.user.UserRepository;
import org.example.rest.security.user.UserRole;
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
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final RoomRepository roomRepository;
    private final CancellationPolicyRepository cancellationPolicyRepository;

    @Override
    public BookingResponseDto create(BookingRequestDto dto) {
        // resolve the authenticated user from the JWT — never trust the client to send this
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null)
            throw new IllegalArgumentException("Could not resolve authenticated user");

        // fetch the room — gives us access to the hotel and the assigned policy ID
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + dto.getRoomId()));

        // block booking if the room is inactive — under maintenance, renovation, or retired
        if (!Boolean.TRUE.equals(room.getActive()))
            throw new BookingForbiddenActionException(
                    "Room id=" + room.getId() + " is not available for booking. It may be under maintenance or temporarily unavailable.");

        Booking booking = mapper.toEntity(dto, userId, room);

        // ── Copy cancellation policy snapshot ─────────────────────────────────
        // The room holds a cancellationPolicyId referencing one of the hotel's policies.
        // We fetch that policy and copy its terms into the booking as a snapshot.
        // After this point the snapshot is locked in forever — hotel policy changes
        // do not affect existing bookings.
        if (room.getCancellationPolicyId() != null) {
            cancellationPolicyRepository.findById(room.getCancellationPolicyId())
                    .ifPresent(policy -> {
                        booking.setCancellationPolicyName(policy.getName());
                        booking.setCancellationPolicyDescription(policy.getDescription());
                        booking.setCancellationDaysBeforeCheckin(policy.getDaysBeforeCheckin());
                        booking.setCancellationRefundPercentage(policy.getRefundPercentage());
                    });
        }

        Booking saved = repository.save(booking);
        log.info("Created booking id={} for hotelId={} userId={}", saved.getId(), room.getHotel().getId(), userId);

        String hotelName = room.getHotel().getName();

        // Email to the guest
        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                emailService.sendBookingPendingToUser(user.getEmail(), user.getFirstName(), saved, hotelName);
            } catch (Exception e) {
                log.warn("Pending booking email to user could not be sent — {}", e.getMessage());
            }
        });

        // Email to all hotel managers
        userRepository.findAllByRole(UserRole.HOTEL_MANAGER).forEach(manager -> {
            try {
                String guestName = userRepository.findById(saved.getUserId())
                        .map(u -> u.getFirstName() + " " + u.getLastName())
                        .orElse("Guest #" + saved.getUserId());
                emailService.sendBookingPendingToManager(manager.getEmail(), manager.getFirstName(), saved, hotelName, guestName);
            } catch (Exception e) {
                log.warn("Pending booking email to manager could not be sent — {}", e.getMessage());
            }
        });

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

        if (booking.getStatus() == BookingStatus.CONFIRMED)
            throw new BookingForbiddenActionException("This booking has already been confirmed");
        if (booking.getStatus() == BookingStatus.CANCELLED)
            throw new BookingForbiddenActionException("Cannot confirm a cancelled booking");
        if (booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException("Cannot confirm a completed booking");

        booking.setStatus(BookingStatus.CONFIRMED);
        Booking saved = repository.save(booking);
        log.info("Confirmed booking id={}", id);

        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                String hotelName = saved.getRoom() != null && saved.getRoom().getHotel() != null
                        ? saved.getRoom().getHotel().getName() : "the hotel";
                emailService.sendBookingConfirmation(user.getEmail(), user.getFirstName(), saved, hotelName);
            } catch (Exception e) {
                log.warn("Booking confirmation email could not be sent — {}", e.getMessage());
            }
        });

        return mapper.toResponseDto(saved);
    }

    @Override
    public BookingResponseDto cancel(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.getStatus() == BookingStatus.CANCELLED)
            throw new BookingForbiddenActionException("This booking has already been cancelled");
        if (booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException("Cannot cancel a completed booking");

        // ── Smart refund calculation using the snapshot ───────────────────────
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
            booking.setRefundAmount(BigDecimal.ZERO);
            log.info("Booking id={} cancelled with no policy — refundAmount=0", id);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = repository.save(booking);

        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                String hotelName = saved.getRoom() != null && saved.getRoom().getHotel() != null
                        ? saved.getRoom().getHotel().getName() : "the hotel";
                emailService.sendBookingCancellation(user.getEmail(), user.getFirstName(), saved, hotelName);
            } catch (Exception e) {
                log.warn("Booking cancellation email could not be sent — {}", e.getMessage());
            }
        });

        return mapper.toResponseDto(saved);
    }

    @Override
    public BookingResponseDto update(Long id, BookingRequestDto dto) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.getStatus() == BookingStatus.CANCELLED
                || booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException(
                    "Cannot update a booking with status: " + booking.getStatus());

        if (booking.getRoom() == null || !booking.getRoom().getId().equals(dto.getRoomId())) {
            Room room = roomRepository.findById(dto.getRoomId())
                    .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + dto.getRoomId()));

            // block update if the new room is inactive
            if (!Boolean.TRUE.equals(room.getActive()))
                throw new BookingForbiddenActionException(
                        "Room id=" + room.getId() + " is not available for booking. It may be under maintenance or temporarily unavailable.");

            booking.setRoom(room);
        }

        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(dto.getTotalPrice());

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