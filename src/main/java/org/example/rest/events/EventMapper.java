package org.example.rest.events;

public class EventMapper {

    private EventMapper() {

    }

    // DTO -> Entity
    public static Event toEntity(EventRequestDto dto) {
        if (dto == null) return null;
        Event e = new Event();
        apply(dto, e);
        return e;
    }

    public static void apply(EventRequestDto dto, Event e) {
        if (dto == null || e == null) return;

        e.setTitle(dto.getTitle());
        e.setDescription(dto.getDescription());
        e.setCategory(dto.getCategory());
        e.setTags(dto.getTags());
        e.setStartDateTime(dto.getStartDateTime());
        e.setEndDateTime(dto.getEndDateTime());
        e.setTimezone(dto.getTimezone());

        e.setLocationType(dto.getLocationType());
        e.setAddress(dto.getAddress());
        e.setCity(dto.getCity());
        e.setLatitude(dto.getLatitude());
        e.setLongitude(dto.getLongitude());

        e.setPrice(dto.getPrice());
        e.setCurrency(dto.getCurrency());
        e.setCapacityTotal(dto.getCapacityTotal());

        e.setMaxPerUser(dto.getMaxPerUser());
        e.setBookingCutoffMinutes(dto.getBookingCutoffMinutes());

        e.setPhotos(dto.getPhotos());
        e.setBannerImageUrl(dto.getBannerImageUrl());

        if (dto.getStatus() != null) {
            e.setStatus(dto.getStatus());
        }
        if (dto.getIsFeatured() != null) {
            e.setIsFeatured(dto.getIsFeatured());
        }

        e.setCancellationPolicy(dto.getCancellationPolicy());
        e.setRefundPercent(dto.getRefundPercent());
        e.setRequiresApproval(dto.getRequiresApproval());
    }

    // Entity -> DTO
    public static EventResponseDto toDto(Event e) {
        if (e == null) return null;

        EventResponseDto dto = new EventResponseDto();

        dto.setId(e.getId());
        dto.setHotelId(e.getHotelId());
        dto.setCreatedBy(e.getCreatedBy());

        dto.setTitle(e.getTitle());
        dto.setDescription(e.getDescription());
        dto.setCategory(e.getCategory());
        dto.setTags(e.getTags());

        dto.setStartDateTime(e.getStartDateTime());
        dto.setEndDateTime(e.getEndDateTime());
        dto.setTimezone(e.getTimezone());

        dto.setLocationType(e.getLocationType());
        dto.setAddress(e.getAddress());
        dto.setCity(e.getCity());
        dto.setLatitude(e.getLatitude());
        dto.setLongitude(e.getLongitude());

        dto.setPrice(e.getPrice());
        dto.setCurrency(e.getCurrency());
        dto.setCapacityTotal(e.getCapacityTotal());

        dto.setMaxPerUser(e.getMaxPerUser());
        dto.setBookingCutoffMinutes(e.getBookingCutoffMinutes());

        dto.setPhotos(e.getPhotos());
        dto.setBannerImageUrl(e.getBannerImageUrl());

        dto.setStatus(e.getStatus());
        dto.setIsFeatured(e.getIsFeatured());

        dto.setCancellationPolicy(e.getCancellationPolicy());
        dto.setRefundPercent(e.getRefundPercent());
        dto.setRequiresApproval(e.getRequiresApproval());

        dto.setAvgRating(e.getAvgRating());
        dto.setReviewsCount(e.getReviewsCount());

        dto.setCreatedAt(e.getCreatedAt());
        dto.setUpdatedAt(e.getUpdatedAt());

        return dto;
    }
}