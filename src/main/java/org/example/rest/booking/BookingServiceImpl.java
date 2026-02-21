package org.example.rest.booking;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository repository;
    private final BookingMapper mapper;

    @Override
    public BookingResponseDto create(BookingRequestDto dto) {
        Booking booking = mapper.toEntity(dto);
        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public BookingResponseDto getById(Long id) {
        Booking booking = repository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException(id));
        return mapper.toResponseDto(booking);
    }

    @Override
    public Page<BookingResponseDto> getAll(Long userId, BookingStatus status, String referenceType, Double minPrice, Double maxPrice, Pageable pageable) {
        Specification<Booking> spec = Specification
                .where(BookingSpecification.hasUserId(userId))
                .and(BookingSpecification.hasStatus(status))
                .and(BookingSpecification.hasReferenceType(referenceType))
                .and(BookingSpecification.minPrice(minPrice))
                .and(BookingSpecification.maxPrice(maxPrice));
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

        booking.setReferenceId(dto.getReferenceId());
        booking.setReferenceType(dto.getReferenceType());
        booking.setNumberOfGuests(dto.getNumberOfGuests());
        booking.setTotalPrice(dto.getTotalPrice());

        return mapper.toResponseDto(repository.save(booking));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id))
            throw new BookingNotFoundException(id);
        repository.deleteById(id);
    }
}