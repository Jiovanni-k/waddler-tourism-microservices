package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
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
        if (booking.getStatus() != BookingStatus.PENDING)
            throw new BookingForbiddenActionException("Only pending bookings can be confirmed");
        booking.setStatus(BookingStatus.CONFIRMED);
        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public BookingResponseDto cancel(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        if (booking.getStatus() == BookingStatus.COMPLETED)
            throw new BookingForbiddenActionException("Completed bookings cannot be cancelled");
        booking.setStatus(BookingStatus.CANCELLED);
        return mapper.toResponseDto(repository.save(booking));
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