package org.example.rest.hotel;

import org.example.rest.PagedResponse;
import org.springframework.data.domain.Pageable;

public interface HotelService {
    PagedResponse<HotelSummaryDto> list(String city, String q, HotelStatus status, Boolean hasReservations, Pageable pageable);
    HotelResponseDto getById(Long id);
    HotelResponseDto createHotel(Long createdBy, HotelRequestDto dto);
    HotelResponseDto updateHotel(Long id, HotelRequestDto dto);
    void delete(Long id);
}
