package org.example.rest.booking;

import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.springframework.data.domain.*;

public interface BookingService {

    BookingResponseDto create(BookingRequestDto dto);
    BookingResponseDto getById(Long id);

    Page<BookingResponseDto> getAll(
            Long userId,
            BookingStatus status,
            Long roomTypeId,
            Double minPrice,
            Double maxPrice,
            Long cancellationPolicyId,
            CancellationPolicyName policyName,
            Pageable pageable
    );

    BookingResponseDto confirm(Long id);

    BookingResponseDto cancel(Long id);

    BookingResponseDto update(Long id, BookingRequestDto dto);

    void delete(Long id);
}