package org.example.rest.hotel;

import org.example.rest.amenity.AmenityDto;
import org.example.rest.roomType.RoomType;
import org.example.rest.roomType.RoomTypeDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class HotelMapper {
    private HotelMapper() {}

    // ── CREATE ────────────────────────────────────────────────────────────────

    public static Hotel toEntity(HotelRequestDto.CreateRequest dto) {
        if (dto == null) return null;
        return Hotel.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .historicalBackground(dto.getHistoricalBackground())
                .address(dto.getAddress())
                .city(dto.getCity())
                .region(dto.getRegion())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
                .starRating(dto.getStarRating())
                .phoneNumber(dto.getPhoneNumber())
                .email(dto.getEmail())
                .websiteUrl(dto.getWebsiteUrl())
                .coverImageUrl(dto.getCoverImageUrl())
                .galleryImageUrls(dto.getGalleryImageUrls() != null
                        ? dto.getGalleryImageUrls() : List.of())
                .status(HotelStatus.ACTIVE)
                .build();
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    public static void applyUpdate(HotelRequestDto.UpdateRequest dto, Hotel hotel) {
        if (dto == null || hotel == null) return;
        if (dto.getName()                != null) hotel.setName(dto.getName());
        if (dto.getDescription()         != null) hotel.setDescription(dto.getDescription());
        if (dto.getHistoricalBackground()!= null) hotel.setHistoricalBackground(dto.getHistoricalBackground());
        if (dto.getAddress()             != null) hotel.setAddress(dto.getAddress());
        if (dto.getCity()                != null) hotel.setCity(dto.getCity());
        if (dto.getRegion()              != null) hotel.setRegion(dto.getRegion());
        if (dto.getStarRating()          != null) hotel.setStarRating(dto.getStarRating());
        if (dto.getPhoneNumber()         != null) hotel.setPhoneNumber(dto.getPhoneNumber());
        if (dto.getEmail()               != null) hotel.setEmail(dto.getEmail());
        if (dto.getWebsiteUrl()          != null) hotel.setWebsiteUrl(dto.getWebsiteUrl());
        if (dto.getCoverImageUrl()       != null) hotel.setCoverImageUrl(dto.getCoverImageUrl());
        if (dto.getGalleryImageUrls()    != null) hotel.setGalleryImageUrls(dto.getGalleryImageUrls());
        if (dto.getStatus()              != null) hotel.setStatus(dto.getStatus());
    }

    // ── TO DETAIL RESPONSE ────────────────────────────────────────────────────

    public static HotelResponseDto.DetailResponse toDetailResponse(Hotel hotel) {
        if (hotel == null) return null;

        List<AmenityDto.Response> amenities = hotel.getAmenities().stream()
                .map(a -> AmenityDto.Response.builder()
                        .id(a.getId())
                        .name(a.getName())
                        .description(a.getDescription())
                        .iconCode(a.getIconCode())
                        .category(a.getCategory())
                        .build())
                .collect(Collectors.toList());

        List<RoomTypeDto.SummaryResponse> roomTypes = hotel.getRoomTypes().stream()
                .map(rt -> RoomTypeDto.SummaryResponse.builder()
                        .id(rt.getId())
                        .name(rt.getName())
                        .maxCapacity(rt.getMaxCapacity())
                        .totalRooms(rt.getTotalRooms())
                        .basePrice(rt.getBasePrice())
                        .bedType(rt.getBedType())
                        .active(rt.getActive())
                        .build())
                .collect(Collectors.toList());

        return HotelResponseDto.DetailResponse.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .description(hotel.getDescription())
                .historicalBackground(hotel.getHistoricalBackground())
                .address(hotel.getAddress())
                .city(hotel.getCity())
                .region(hotel.getRegion())
                .latitude(hotel.getLatitude())
                .longitude(hotel.getLongitude())
                .starRating(hotel.getStarRating())
                .averageGuestRating(hotel.getAverageGuestRating())
                .phoneNumber(hotel.getPhoneNumber())
                .email(hotel.getEmail())
                .websiteUrl(hotel.getWebsiteUrl())
                .coverImageUrl(hotel.getCoverImageUrl())
                .galleryImageUrls(hotel.getGalleryImageUrls())
                .status(hotel.getStatus())
                .managerId(hotel.getManagerId())
                .amenities(amenities)
                .roomTypes(roomTypes)
                .createdAt(hotel.getCreatedAt())
                .updatedAt(hotel.getUpdatedAt())
                .build();
    }

    // ── TO SUMMARY RESPONSE ───────────────────────────────────────────────────

    public static HotelResponseDto.SummaryResponse toSummaryResponse(Hotel hotel) {
        if (hotel == null) return null;

        BigDecimal lowestPrice = hotel.getRoomTypes().stream()
                .filter(rt -> Boolean.TRUE.equals(rt.getActive()))
                .map(RoomType::getBasePrice)
                .min(BigDecimal::compareTo)
                .orElse(null);

        return HotelResponseDto.SummaryResponse.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .city(hotel.getCity())
                .region(hotel.getRegion())
                .starRating(hotel.getStarRating())
                .averageGuestRating(hotel.getAverageGuestRating())
                .coverImageUrl(hotel.getCoverImageUrl())
                .status(hotel.getStatus())
                .lowestRoomPrice(lowestPrice)
                .build();
    }
}