package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.cancellationpolicy.CancellationPolicyRepository;
import org.example.rest.loyalty.LoyaltyService;
import org.example.rest.notification.EmailService;
import org.example.rest.room.Room;
import org.example.rest.room.RoomRepository;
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
import java.util.List;
import java.util.Objects;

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
    private final LoyaltyService loyaltyService;

    @Override
    public BookingResponseDto create(BookingRequestDto dto, Long userId) {
        if (Objects.isNull(userId))
            throw new IllegalArgumentException("Could not resolve authenticated user");

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + dto.getRoomId()));

        if (!Boolean.TRUE.equals(room.getActive()))
            throw new BookingForbiddenActionException(
                    "Room id=" + room.getId() + " is not available for booking. It may be under maintenance or temporarily unavailable.");

        validateBookingRequest(dto, room);
        validateNoOverlap(room.getId(), dto.getCheckInDate(), dto.getCheckOutDate());

        Booking booking = mapper.toEntity(dto, userId, room);
        booking.setTotalPrice(
                calculateTotalPrice(room, dto.getCheckInDate(), dto.getCheckOutDate())
        );

        if (Objects.nonNull(room.getCancellationPolicyId())) {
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

        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                emailService.sendBookingPendingToUser(user.getEmail(), user.getFirstName(), saved, hotelName);
            } catch (Exception e) {
                log.warn("Pending booking email to user could not be sent — {}", e.getMessage());
            }
        });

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
    public BookingResponseDto getById(Long id, Long currentUserId, String role) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if ("ADMIN".equals(role)) {
            return mapper.toResponseDto(booking);
        }

        if ("USER".equals(role)) {
            if (!Objects.equals(booking.getUserId(), currentUserId)) {
                throw new BookingAccessDeniedException("You are not allowed to view this booking");
            }
            return mapper.toResponseDto(booking);
        }

        if ("HOTEL_MANAGER".equals(role)) {
            Long managerId = booking.getRoom() != null
                    && booking.getRoom().getHotel() != null
                    ? booking.getRoom().getHotel().getManagerId()
                    : null;

            if (!Objects.equals(managerId, currentUserId)) {
                throw new BookingAccessDeniedException("You are not allowed to view this booking");
            }
            return mapper.toResponseDto(booking);
        }

        throw new BookingAccessDeniedException("You are not allowed to view this booking");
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
    public BookingResponseDto confirm(Long id, Long currentUserId, String role) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        validateBookingAccess(booking, currentUserId, role);

        if (Objects.equals(booking.getStatus(), BookingStatus.CONFIRMED))
            throw new BookingForbiddenActionException("This booking has already been confirmed");
        if (Objects.equals(booking.getStatus(), BookingStatus.CANCELLED))
            throw new BookingForbiddenActionException("Cannot confirm a cancelled booking");
        if (Objects.equals(booking.getStatus(), BookingStatus.COMPLETED))
            throw new BookingForbiddenActionException("Cannot confirm a completed booking");

        booking.setStatus(BookingStatus.CONFIRMED);
        Booking saved = repository.save(booking);
        log.info("Confirmed booking id={}", id);

        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                String hotelName = Objects.nonNull(saved.getRoom()) && Objects.nonNull(saved.getRoom().getHotel())
                        ? saved.getRoom().getHotel().getName() : "the hotel";
                emailService.sendBookingConfirmation(user.getEmail(), user.getFirstName(), saved, hotelName);
            } catch (Exception e) {
                log.warn("Booking confirmation email could not be sent — {}", e.getMessage());
            }
        });

        try {
            loyaltyService.awardBookingPoints(
                    saved.getUserId(),
                    saved.getId(),
                    Objects.nonNull(saved.getNumberOfGuests()) ? saved.getNumberOfGuests() : 1
            );
        } catch (Exception e) {
            log.warn("Loyalty points could not be awarded — {}", e.getMessage());
        }

        return mapper.toResponseDto(saved);
    }

    @Override
    public BookingResponseDto cancel(Long id, Long currentUserId, String role) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        validateBookingAccess(booking, currentUserId, role);

        if (Objects.equals(booking.getStatus(), BookingStatus.CANCELLED))
            throw new BookingForbiddenActionException("This booking has already been cancelled");
        if (Objects.equals(booking.getStatus(), BookingStatus.COMPLETED))
            throw new BookingForbiddenActionException("Cannot cancel a completed booking");

        String hotelName = Objects.nonNull(booking.getRoom()) && Objects.nonNull(booking.getRoom().getHotel())
                ? booking.getRoom().getHotel().getName() : "the hotel";

        boolean hasPolicy = Objects.nonNull(booking.getCancellationPolicyName())
                && Objects.nonNull(booking.getCancellationDaysBeforeCheckin())
                && Objects.nonNull(booking.getCancellationRefundPercentage())
                && Objects.nonNull(booking.getCheckInDate())
                && Objects.nonNull(booking.getTotalPrice());

        if (hasPolicy) {
            long daysUntilCheckIn = ChronoUnit.DAYS.between(LocalDate.now(), booking.getCheckInDate());

            if (daysUntilCheckIn >= booking.getCancellationDaysBeforeCheckin()) {
                BigDecimal refund = BigDecimal.valueOf(booking.getTotalPrice())
                        .multiply(booking.getCancellationRefundPercentage())
                        .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
                booking.setRefundAmount(refund);
                booking.setStatus(BookingStatus.CANCELLED);
                Booking saved = repository.save(booking);
                log.info("Booking id={} cancelled with refund={}", id, refund);

                userRepository.findById(saved.getUserId()).ifPresent(user -> {
                    try {
                        emailService.sendBookingCancellation(user.getEmail(), user.getFirstName(), saved, hotelName);
                    } catch (Exception e) {
                        log.warn("Booking cancellation email could not be sent — {}", e.getMessage());
                    }
                });

                if (refund.compareTo(BigDecimal.ZERO) > 0) {
                    userRepository.findById(saved.getUserId()).ifPresent(user -> {
                        try {
                            emailService.sendRefundConfirmation(user.getEmail(), user.getFirstName(), saved, hotelName);
                        } catch (Exception e) {
                            log.warn("Refund confirmation email could not be sent — {}", e.getMessage());
                        }
                    });
                }

                return mapper.toResponseDto(saved);

            } else {
                log.info("Booking id={} cancellation denied — policy violation, daysUntilCheckIn={}", id, daysUntilCheckIn);
                userRepository.findById(booking.getUserId()).ifPresent(user -> {
                    try {
                        emailService.sendCancellationPolicyViolation(
                                user.getEmail(), user.getFirstName(), booking, hotelName, daysUntilCheckIn);
                    } catch (Exception e) {
                        log.warn("Policy violation email could not be sent — {}", e.getMessage());
                    }
                });
                throw new BookingForbiddenActionException(
                        "Cancellation not allowed — check-in is in " + daysUntilCheckIn
                                + " days, but policy requires at least "
                                + booking.getCancellationDaysBeforeCheckin() + " days notice.");
            }
        }

        booking.setRefundAmount(BigDecimal.ZERO);
        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = repository.save(booking);
        log.info("Booking id={} cancelled with no policy — refundAmount=0", id);

        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                emailService.sendBookingCancellation(user.getEmail(), user.getFirstName(), saved, hotelName);
            } catch (Exception e) {
                log.warn("Booking cancellation email could not be sent — {}", e.getMessage());
            }
        });

        return mapper.toResponseDto(saved);
    }

    @Override
    public PagedResponse<BookingResponseDto> listByHotelIds(
            List<Long> hotelIds,
            BookingStatus status,
            Double minPrice,
            Double maxPrice,
            CancellationPolicyName policyName,
            Pageable pageable) {

        Specification<Booking> spec = Specification
                .where(BookingSpecification.hasHotelIdIn(hotelIds))
                .and(BookingSpecification.hasStatus(status))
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
    public BookingResponseDto update(Long id, BookingRequestDto dto, Long currentUserId, String role) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        validateBookingAccess(booking, currentUserId, role);

        if (Objects.equals(booking.getStatus(), BookingStatus.CANCELLED)
                || Objects.equals(booking.getStatus(), BookingStatus.COMPLETED)) {
            throw new BookingForbiddenActionException(
                    "Cannot update a booking with status: " + booking.getStatus());
        }

        if (Objects.isNull(booking.getRoom()) || !Objects.equals(booking.getRoom().getId(), dto.getRoomId())) {
            Room room = roomRepository.findById(dto.getRoomId())
                    .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + dto.getRoomId()));

            if (!Boolean.TRUE.equals(room.getActive())) {
                throw new BookingForbiddenActionException(
                        "Room id=" + room.getId() + " is not available for booking. It may be under maintenance or temporarily unavailable.");
            }

            booking.setRoom(room);
        }

        validateBookingRequest(dto, booking.getRoom());
        validateNoOverlapForUpdate(
                booking.getId(),
                booking.getRoom().getId(),
                dto.getCheckInDate(),
                dto.getCheckOutDate()
        );

        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(
                calculateTotalPrice(booking.getRoom(), dto.getCheckInDate(), dto.getCheckOutDate())
        );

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

    private void validateBookingRequest(BookingRequestDto dto, Room room) {
        if (dto.getCheckInDate() == null || dto.getCheckOutDate() == null) {
            throw new BookingForbiddenActionException("Check-in and check-out dates are required");
        }

        if (!dto.getCheckInDate().isBefore(dto.getCheckOutDate())) {
            throw new BookingForbiddenActionException("Check-out date must be after check-in date");
        }

        if (dto.getCheckInDate().isBefore(LocalDate.now())) {
            throw new BookingForbiddenActionException("Check-in date cannot be in the past");
        }

        if (dto.getNumberOfGuests() == null || dto.getNumberOfGuests() < 1) {
            throw new BookingForbiddenActionException("Number of guests must be at least 1");
        }

        if (room.getMaxCapacity() != null && dto.getNumberOfGuests() > room.getMaxCapacity()) {
            throw new BookingForbiddenActionException(
                    "Number of guests exceeds room capacity of " + room.getMaxCapacity());
        }

    }

    private void validateNoOverlap(Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        boolean overlapping = repository.existsOverlappingBooking(
                roomId,
                checkInDate,
                checkOutDate,
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)
        );

        if (overlapping) {
            throw new BookingConflictException("This room is already booked for the selected dates");
        }
    }

    private void validateNoOverlapForUpdate(Long bookingId, Long roomId, LocalDate checkInDate, LocalDate checkOutDate) {
        boolean overlapping = repository.existsOverlappingBookingExcludingCurrent(
                bookingId,
                roomId,
                checkInDate,
                checkOutDate,
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)
        );

        if (overlapping) {
            throw new BookingConflictException("This room is already booked for the selected dates");
        }
    }
    private double calculateTotalPrice(Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate == null || checkOutDate == null) {
            throw new BookingForbiddenActionException("Check-in and check-out dates are required");
        }

        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);

        if (nights < 1) {
            throw new BookingForbiddenActionException("Booking must be for at least 1 night");
        }

        if (room.getBasePrice() == null) {
            throw new BookingForbiddenActionException("Room base price is not set");
        }

        return room.getBasePrice()
                .multiply(BigDecimal.valueOf(nights))
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private void validateBookingAccess(Booking booking, Long currentUserId, String role) {
        if ("ADMIN".equals(role)) {
            return;
        }

        if ("USER".equals(role)) {
            if (!Objects.equals(booking.getUserId(), currentUserId)) {
                throw new BookingAccessDeniedException("You are not allowed to access this booking");
            }
            return;
        }

        if ("HOTEL_MANAGER".equals(role)) {
            Long managerId = booking.getRoom() != null
                    && booking.getRoom().getHotel() != null
                    ? booking.getRoom().getHotel().getManagerId()
                    : null;

            if (!Objects.equals(managerId, currentUserId)) {
                throw new BookingAccessDeniedException("You are not allowed to access this booking");
            }
            return;
        }

        throw new BookingAccessDeniedException("You are not allowed to access this booking");
    }
}

