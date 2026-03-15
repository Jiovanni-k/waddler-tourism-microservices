package org.example.rest.hotel;

import lombok.*;
import org.example.rest.amenity.AmenityDto;
import org.example.rest.roomType.RoomTypeDto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public class HotelResponseDto {


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DetailResponse {

        private Long id;
        private String name;
        private String description;
        private String historicalBackground;
        private String address;
        private String city;
        private String region;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private Integer starRating;
        private BigDecimal averageGuestRating;
        private String phoneNumber;
        private String email;
        private String websiteUrl;
        private String coverImageUrl;
        private List<String> galleryImageUrls;
        private HotelStatus status;
        private Long managerId;
        private List<AmenityDto.Response> amenities;   // ← owned by amenity package
        private List<RoomTypeDto.SummaryResponse> roomTypes; // ← owned by hotel package
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryResponse {

        private Long id;
        private String name;
        private String city;
        private String region;
        private Integer starRating;
        private BigDecimal averageGuestRating;
        private String coverImageUrl;
        private HotelStatus status;
        private BigDecimal lowestRoomPrice;
    }
}
