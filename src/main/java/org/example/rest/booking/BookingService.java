package org.example.rest.booking;

import org.example.rest.PagedResponse;
import org.springframework.data.domain.Pageable;

public interface BookingService {

    BookingResponseDto create(BookingRequestDto dto);

    BookingResponseDto getById(Long id);

    PagedResponse<BookingResponseDto> list(
            Long userId,
            BookingStatus status,
            Long hotelId,
            Double minPrice,
            Double maxPrice,
            CancellationPolicyName policyName,
            Pageable pageable
    );

    BookingResponseDto update(Long id, BookingRequestDto dto);

    BookingResponseDto confirm(Long id);

    // admin/manager sets the cancellation policy on an existing booking
    BookingResponseDto setPolicy(Long id, BookingPolicyRequestDto dto);

    // calculates refund based on the embedded policy and days until check-in, then cancels
    // if no policy is set, cancels with refundAmount = 0
    BookingResponseDto cancel(Long id);

    void delete(Long id);
}