package org.example.rest.hotel;

import java.util.ArrayList;
import java.util.List;

public class HotelMapper {

    private HotelMapper() {}

    public static Hotel toEntity(HotelRequestDto dto) {
        if (dto == null) return null;
        Hotel h = new Hotel();
        apply(dto, h);
        return h;
    }

    public static void apply(HotelRequestDto dto, Hotel h) {
        if (dto == null || h == null) return;
        h.setName(dto.getName());
        h.setDescription(dto.getDescription());
        if (dto.getStars() != null) h.setStars(dto.getStars());

        h.setCity(dto.getCity());
        h.setAddress(dto.getAddress());
        h.setLatitude(dto.getLatitude());
        h.setLongitude(dto.getLongitude());

        h.setPhotos(dto.getPhotos());
        h.setLicenseDocument(dto.getLicenseDocument());

        if (dto.getStatus() != null) h.setStatus(dto.getStatus());

        if (dto.getCapacityTotal() != null) h.setCapacityTotal(dto.getCapacityTotal());
        if (dto.getCapacityAvailable() != null) h.setCapacityAvailable(dto.getCapacityAvailable());
    }

    public static HotelResponseDto toDto(Hotel h) {
        if (h == null) return null;
        HotelResponseDto dto = new HotelResponseDto();
        dto.setId(h.getId());
        dto.setName(h.getName());
        dto.setDescription(h.getDescription());
        dto.setStars(h.getStars());

        dto.setCity(h.getCity());
        dto.setAddress(h.getAddress());
        dto.setLatitude(h.getLatitude());
        dto.setLongitude(h.getLongitude());

        dto.setPhotos(h.getPhotos());
        dto.setLicenseDocument(h.getLicenseDocument());

        dto.setStatus(h.getStatus());

        dto.setCapacityTotal(h.getCapacityTotal());
        dto.setCapacityAvailable(h.getCapacityAvailable());

        dto.setAvgRating(h.getAvgRating());
        dto.setReviewsCount(h.getReviewsCount());

        dto.setCreatedBy(h.getCreatedBy());
        dto.setCreatedAt(h.getCreatedAt());
        dto.setUpdatedAt(h.getUpdatedAt());

        if (h.getTableReservations() != null && !h.getTableReservations().isEmpty()) {
            dto.setTableReservations(h.getTableReservations());
        }

        return dto;
    }

    public static HotelSummaryDto toSummaryDto(Hotel h) {
        if (h == null) return null;
        HotelSummaryDto dto = new HotelSummaryDto();
        dto.setId(h.getId());
        dto.setName(h.getName());
        dto.setCity(h.getCity());
        dto.setAvgRating(h.getAvgRating());
        dto.setReviewsCount(h.getReviewsCount());
        dto.setStatus(h.getStatus());

        dto.setCapacityTotal(h.getCapacityTotal());
        dto.setCapacityAvailable(h.getCapacityAvailable());

        return dto;
    }
}
