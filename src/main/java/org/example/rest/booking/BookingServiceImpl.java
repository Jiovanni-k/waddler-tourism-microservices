package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.example.rest.hotel.HotelRepository;
import org.example.rest.notification.EmailService;
import org.example.rest.security.user.UserRepository;
import org.example.rest.security.user.UserRole;
import org.example.rest.cancellationpolicy.CancellationPolicy;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.cancellationpolicy.CancellationPolicyRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository repository;
    private final BookingMapper mapper;
    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final EmailService emailService;

    @Override
    public BookingResponseDto create(BookingRequestDto dto) {
        Booking booking = mapper.toEntity(dto);
        Booking saved = repository.save(booking);

        String hotelName = hotelRepository.findById(saved.getHotelId())
                .map(h -> h.getName())
                .orElse("Hotel #" + saved.getHotelId());

        // Email to the guest: booking received, pending confirmation
        userRepository.findById(saved.getUserId()).ifPresent(user -> {
            try {
                emailService.sendBookingPendingToUser(user.getEmail(), user.getFirstName(), saved, hotelName);
            } catch (Exception e) {
                System.out.println("Warning: pending booking email to user could not be sent — " + e.getMessage());
            }
        });

        // Email to all hotel managers: new booking needs confirmation
        userRepository.findAllByRole(UserRole.HOTEL_MANAGER).forEach(manager -> {
            try {
                String guestName = userRepository.findById(saved.getUserId())
                        .map(u -> u.getFirstName() + " " + u.getLastName())
                        .orElse("Guest #" + saved.getUserId());
                emailService.sendBookingPendingToManager(manager.getEmail(), manager.getFirstName(), saved, hotelName, guestName);
            } catch (Exception e) {
                System.out.println("Warning: pending booking email to manager could not be sent — " + e.getMessage());
            }
        });

        return mapper.toResponseDto(saved);
    private final CancellationPolicyRepository cancellationPolicyRepository;

    @Override
    public BookingResponseDto create(BookingRequestDto dto) {
        CancellationPolicy policy = null;
        if (dto.getCancellationPolicyId() != null) {
            policy = cancellationPolicyRepository
                    .findById(dto.getCancellationPolicyId())
                    .orElseThrow(() -> new RuntimeException("CancellationPolicy not found with id: " + dto.getCancellationPolicyId()));
        }
        Booking booking = mapper.toEntity(dto, policy);
        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public BookingResponseDto getById(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return mapper.toResponseDto(booking);
    }

    @Override
    public Page<BookingResponseDto> getAll(Long userId, BookingStatus status, Long roomTypeId,
                                           Double minPrice, Double maxPrice, Pageable pageable) {
    public Page<BookingResponseDto> getAll(Long userId, BookingStatus status,
                                           Long roomTypeId, Double minPrice, Double maxPrice,
                                           Long cancellationPolicyId, CancellationPolicyName policyName,
                                           Pageable pageable) {
        Specification<Booking> spec = Specification
                .where(BookingSpecification.hasUserId(userId))
                .and(BookingSpecification.hasStatus(status))
                .and(BookingSpecification.minPrice(minPrice))
                .and(BookingSpecification.maxPrice(maxPrice))
                .and(BookingSpecification.hasCancellationPolicyId(cancellationPolicyId))
                .and(BookingSpecification.hasCancellationPolicyName(policyName)); ;
        return repository.findAll(spec, pageable).map(mapper::toResponseDto);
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
        BookingResponseDto response = mapper.toResponseDto(repository.save(booking));

        userRepository.findById(booking.getUserId()).ifPresent(user -> {
            try {
                String hotelName = hotelRepository.findById(booking.getHotelId())
                        .map(h -> h.getName())
                        .orElse("Hotel #" + booking.getHotelId());
                emailService.sendBookingConfirmation(user.getEmail(), user.getFirstName(), booking, hotelName);
            } catch (Exception e) {
                System.out.println("Warning: booking confirmation email could not be sent — " + e.getMessage());
            }
        });

        return response;
    }

    @Override
    public BookingResponseDto cancel(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));

        if (booking.getStatus() == BookingStatus.CANCELLED)
            throw new BookingForbiddenActionException("This booking has already been cancelled");
        if (booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException("Cannot cancel a completed booking");

        booking.setStatus(BookingStatus.CANCELLED);
        BookingResponseDto response = mapper.toResponseDto(repository.save(booking));

        userRepository.findById(booking.getUserId()).ifPresent(user -> {
            try {
                String hotelName = hotelRepository.findById(booking.getHotelId())
                        .map(h -> h.getName())
                        .orElse("Hotel #" + booking.getHotelId());
                emailService.sendBookingCancellation(user.getEmail(), user.getFirstName(), booking, hotelName);
            } catch (Exception e) {
                System.out.println("Warning: booking cancellation email could not be sent — " + e.getMessage());
            }
        });

        return response;
    }

    @Override
    public BookingResponseDto update(Long id, BookingRequestDto dto) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        booking.setHotelId(dto.getHotelId());
        booking.setRoomTypeId(dto.getRoomTypeId());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(dto.getTotalPrice());

        if (dto.getCancellationPolicyId() != null) {
            CancellationPolicy policy = cancellationPolicyRepository
                    .findById(dto.getCancellationPolicyId())
                    .orElseThrow(() -> new RuntimeException("CancellationPolicy not found with id: " + dto.getCancellationPolicyId()));
            booking.setCancellationPolicy(policy);
        } else {
            booking.setCancellationPolicy(null);
        }


        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id))
            throw new BookingNotFoundException(id);
        repository.deleteById(id);
    }
}