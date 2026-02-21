package org.example.rest.booking;

import org.springframework.data.domain.*;

public interface BookingService {

    BookingResponseDto create(BookingRequestDto dto);

    BookingResponseDto getById(Long id);

    Page<BookingResponseDto> getAll(
            Long userId,
            BookingStatus status,
            String referenceType,
            Double minPrice,
            Double maxPrice,
            Pageable pageable
    );

    BookingResponseDto confirm(Long id);

    BookingResponseDto cancel(Long id);

    BookingResponseDto update(Long id, BookingRequestDto dto);

    void delete(Long id);
}