package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.cancellationpolicy.CancellationPolicy;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.cancellationpolicy.CancellationPolicyNotFoundException;
import org.example.rest.cancellationpolicy.CancellationPolicyRepository;
import org.example.rest.cancellationpolicy.CancellationPolicyNotBelongToHotelException;
import org.example.rest.hotel.HotelRepository;
import org.example.rest.notification.EmailService;
import org.example.rest.roomType.RoomType;
import org.example.rest.roomType.RoomTypeRepository;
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
    private final HotelRepository hotelRepository;
    private final EmailService emailService;
    private final CancellationPolicyRepository cancellationPolicyRepository;
    private final RoomTypeRepository roomTypeRepository;

    @Override
    public BookingResponseDto create(BookingRequestDto dto) {
        // fetch the room type — this gives us access to the hotel as well
        RoomType roomType = roomTypeRepository.findById(dto.getRoomTypeId())
                .orElseThrow(() -> new IllegalArgumentException("Room type not found with id: " + dto.getRoomTypeId()));

        Booking booking = mapper.toEntity(dto, roomType);

        // ── Copy cancellation policy snapshot if provided ─────────────────────
        if (dto.getCancellationPolicyId() != null) {
            CancellationPolicy policy = cancellationPolicyRepository
                    .findById(dto.getCancellationPolicyId())
                    .orElseThrow(() -> new CancellationPolicyNotFoundException(dto.getCancellationPolicyId()));

            // verify the policy belongs to the same hotel as the room type
            Long hotelId = roomType.getHotel().getId();
            if (!policy.getHotel().getId().equals(hotelId))
                throw new CancellationPolicyNotBelongToHotelException(dto.getCancellationPolicyId(), hotelId);

            booking.setCancellationPolicyName(policy.getName());
            booking.setCancellationPolicyDescription(policy.getDescription());
            booking.setCancellationDaysBeforeCheckin(policy.getDaysBeforeCheckin());
            booking.setCancellationRefundPercentage(policy.getRefundPercentage());
        }

        Booking saved = repository.save(booking);
        log.info("Created booking id={} for hotelId={}", saved.getId(), roomType.getHotel().getId());

        String hotelName = roomType.getHotel().getName();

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
                String hotelName = saved.getRoomType().getHotel().getName();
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
            booking.setRefundAmount(BigDecimal.ZERO);
            log.info("Booking id={} cancelled with no policy — refundAmount=0", id);
        }

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = repository.save(booking);

        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                String hotelName = saved.getRoomType().getHotel().getName();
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

        // if roomType is changing, fetch the new one
        if (!booking.getRoomType().getId().equals(dto.getRoomTypeId())) {
            RoomType roomType = roomTypeRepository.findById(dto.getRoomTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("Room type not found with id: " + dto.getRoomTypeId()));
            booking.setRoomType(roomType);
        }

        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(dto.getTotalPrice());
        // cancellation policy is locked in at creation — cannot be changed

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