package org.example.rest.hotel;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface HotelService {

    HotelResponseDto.DetailResponse createHotel(HotelRequestDto.CreateRequest request, Long managerId);

    HotelResponseDto.DetailResponse updateHotel(Long hotelId, HotelRequestDto.UpdateRequest request, Long managerId);

    void deleteHotel(Long hotelId, Long managerId);

    HotelResponseDto.DetailResponse getHotelById(Long hotelId);

    Page<HotelResponseDto.SummaryResponse> listHotels(String city, Integer minStars,
                                                      BigDecimal minRating, Pageable pageable);

    Page<HotelResponseDto.SummaryResponse> searchHotels(String query, Pageable pageable);

    List<HotelResponseDto.SummaryResponse> findNearbyHotels(double lat, double lng, double radiusKm);

    List<HotelResponseDto.SummaryResponse> getHotelsByManager(Long managerId);

    /**
     * Refresh the cached averageGuestRating on the hotel.
     * Called by the Review module after a new review is submitted.
     */
    void refreshAverageRating(Long hotelId);
}