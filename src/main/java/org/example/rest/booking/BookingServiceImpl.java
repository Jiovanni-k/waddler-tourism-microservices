package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.cancellationpolicy.CancellationPolicyRepository;
import org.example.rest.loyalty.LoyaltyService;
import org.example.rest.inventory.Inventory;
import org.example.rest.inventory.InventoryRepository;
import org.example.rest.pricingrule.PricingRuleService;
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
import org.springframework.transaction.annotation.Transactional;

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
    private final PricingRuleService pricingRuleService;
    private final InventoryRepository inventoryRepository;

    @Override
    @Transactional
    public BookingResponseDto create(BookingRequestDto dto, Long userId) {
        if (Objects.isNull(userId))
            throw new IllegalArgumentException("Could not resolve authenticated user");

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + dto.getRoomId()));

        if (!Boolean.TRUE.equals(room.getActive()))
            throw new BookingForbiddenActionException(
                    "Room id=" + room.getId() + " is not available for booking. It may be under maintenance or temporarily unavailable.");

        if (dto.getCheckInDate() == null || dto.getCheckOutDate() == null
                || !dto.getCheckOutDate().isAfter(dto.getCheckInDate()))
            throw new IllegalArgumentException("Check-out date must be after check-in date");

        java.math.BigDecimal calculatedPrice = pricingRuleService.calculateTotalPrice(
                room.getId(), dto.getCheckInDate(), dto.getCheckOutDate());

        LocalDate cursor = dto.getCheckInDate();
        while (cursor.isBefore(dto.getCheckOutDate())) {
            final LocalDate night = cursor;
            Inventory inv = inventoryRepository.findByRoomIdAndDate(room.getId(), night)
                    .orElseThrow(() -> new BookingForbiddenActionException(
                            "No inventory set up for room id=" + room.getId() + " on " + night
                                    + ". Please contact the hotel."));
            if (!inv.hasAvailability(1))
                throw new BookingForbiddenActionException(
                        "Room is fully booked on " + night + ". Please choose different dates.");
            cursor = cursor.plusDays(1);
        }

        cursor = dto.getCheckInDate();
        while (cursor.isBefore(dto.getCheckOutDate())) {
            inventoryRepository.findByRoomIdAndDate(room.getId(), cursor)
                    .ifPresent(inv -> {
                        inv.reserve(1);
                        inventoryRepository.save(inv);
                    });
            cursor = cursor.plusDays(1);
        }
        log.info("Reserved inventory for roomId={} from {} to {}",
                room.getId(), dto.getCheckInDate(), dto.getCheckOutDate());

        Booking booking = mapper.toEntity(dto, userId, room);
        booking.setTotalPrice(calculatedPrice.doubleValue());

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
    @Transactional
    public BookingResponseDto complete(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (!java.util.Objects.equals(booking.getStatus(), BookingStatus.CONFIRMED))
            throw new BookingForbiddenActionException(
                    "Only CONFIRMED bookings can be marked as completed");

        booking.setStatus(BookingStatus.COMPLETED);
        Booking saved = repository.save(booking);
        log.info("Completed booking id={}", id);
        return mapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public BookingResponseDto cancel(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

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
                releaseInventory(saved);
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
        releaseInventory(saved);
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
    @Transactional
    public BookingResponseDto update(Long id, BookingRequestDto dto) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (Objects.equals(booking.getStatus(), BookingStatus.CANCELLED)
                || Objects.equals(booking.getStatus(), BookingStatus.COMPLETED))
            throw new BookingForbiddenActionException(
                    "Cannot update a booking with status: " + booking.getStatus());

        if (Objects.isNull(booking.getRoom()) || !Objects.equals(booking.getRoom().getId(), dto.getRoomId())) {
            Room room = roomRepository.findById(dto.getRoomId())
                    .orElseThrow(() -> new IllegalArgumentException("Room not found with id: " + dto.getRoomId()));

            if (!Boolean.TRUE.equals(room.getActive()))
                throw new BookingForbiddenActionException(
                        "Room id=" + room.getId() + " is not available for booking. It may be under maintenance or temporarily unavailable.");

            booking.setRoom(room);
        }

        boolean datesChanged = !Objects.equals(booking.getCheckInDate(), dto.getCheckInDate())
                || !Objects.equals(booking.getCheckOutDate(), dto.getCheckOutDate());

        if (datesChanged && dto.getCheckInDate() != null && dto.getCheckOutDate() != null
                && dto.getCheckOutDate().isAfter(dto.getCheckInDate())) {

            releaseInventory(booking);

            LocalDate cursor = dto.getCheckInDate();
            while (cursor.isBefore(dto.getCheckOutDate())) {
                final LocalDate night = cursor;
                Inventory inv = inventoryRepository.findByRoomIdAndDate(booking.getRoom().getId(), night)
                        .orElseThrow(() -> new BookingForbiddenActionException(
                                "No inventory set up for room id=" + booking.getRoom().getId()
                                        + " on " + night + ". Please contact the hotel."));
                if (!inv.hasAvailability(1))
                    throw new BookingForbiddenActionException(
                            "Room is fully booked on " + night + ". Please choose different dates.");
                cursor = cursor.plusDays(1);
            }

            cursor = dto.getCheckInDate();
            while (cursor.isBefore(dto.getCheckOutDate())) {
                inventoryRepository.findByRoomIdAndDate(booking.getRoom().getId(), cursor)
                        .ifPresent(inv -> {
                            inv.reserve(1);
                            inventoryRepository.save(inv);
                        });
                cursor = cursor.plusDays(1);
            }
        }

        booking.setCheckInDate(dto.getCheckInDate());
        booking.setCheckOutDate(dto.getCheckOutDate());
        booking.setNumberOfGuests(dto.getNumberOfGuests());

        // Recalculate price server-side on update — never trust client price
        if (dto.getCheckInDate() != null && dto.getCheckOutDate() != null
                && dto.getCheckOutDate().isAfter(dto.getCheckInDate())) {
            java.math.BigDecimal recalculated = pricingRuleService.calculateTotalPrice(
                    booking.getRoom().getId(), dto.getCheckInDate(), dto.getCheckOutDate());
            booking.setTotalPrice(recalculated.doubleValue());
        }

        log.info("Updated booking id={}", id);
        return mapper.toResponseDto(repository.save(booking));
    }

    private void releaseInventory(Booking booking) {
        if (booking.getCheckInDate() == null || booking.getCheckOutDate() == null) return;
        LocalDate cursor = booking.getCheckInDate();
        while (cursor.isBefore(booking.getCheckOutDate())) {
            inventoryRepository.findByRoomIdAndDate(booking.getRoom().getId(), cursor)
                    .ifPresent(inv -> {
                        inv.release(1);
                        inventoryRepository.save(inv);
                    });
            cursor = cursor.plusDays(1);
        }
        log.info("Released inventory for roomId={} from {} to {}",
                booking.getRoom().getId(), booking.getCheckInDate(), booking.getCheckOutDate());
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id))
            throw new BookingNotFoundException(id);
        repository.deleteById(id);
        log.info("Deleted booking id={}", id);
    }
}