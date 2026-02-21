package org.example.rest.events;

/**
 * Maps between Event entity and its DTOs.
 */
public final class EventMapper {

    private EventMapper() {}

    // ── DTO → Entity ─────────────────────────────────────────────────────────

    public static Event toEntity(EventRequestDto request) {
        if (request == null) return null;
        Event event = new Event();
        applyChanges(request, event);
        return event;
    }

    /**
     * Applies fields from the request DTO onto an existing entity.
     * Used for both create (fresh entity) and update (existing entity).
     */
    public static void applyChanges(EventRequestDto request, Event event) {
        if (request == null || event == null) return;

        // Core
        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setTags(request.getTags());

        // Time & place
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());

        event.setLocationType(request.getLocationType());
        event.setAddress(request.getAddress());
        event.setCity(request.getCity());

        // Capacity & pricing
        event.setPrice(request.getPrice());
        event.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");
        event.setCapacityTotal(request.getCapacityTotal());
        event.setMaxPerUser(request.getMaxPerUser() != null ? request.getMaxPerUser() : 1);
        event.setBookingCutoffMinutes(request.getBookingCutoffMinutes() != null ? request.getBookingCutoffMinutes() : 60);

        // Media
        event.setPhotos(request.getPhotos());
        event.setBannerImageUrl(request.getBannerImageUrl());

        // Rules
        event.setRefundEnabled(request.getRefundEnabled() != null ? request.getRefundEnabled() : false);
        event.setRefundPercent(request.getRefundPercent());
        event.setRequiresApproval(request.getRequiresApproval() != null ? request.getRequiresApproval() : false);
    }

    // ── Entity → Response DTO ────────────────────────────────────────────────

    /**
     * Basic mapping — avgRating and reviewsCount will be null.
     * Use toResponseWithRatings() when you need those fields populated.
     */
    public static EventResponseDto toResponse(Event event) {
        if (event == null) return null;

        EventResponseDto response = new EventResponseDto();

        // Identity & relations
        response.setId(event.getId());
        response.setHotelId(event.getHotelId());
        response.setCreatedBy(event.getCreatedBy());

        // Core
        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setCategory(event.getCategory());
        response.setTags(event.getTags());

        // Time & place
        response.setStartDateTime(event.getStartDateTime());
        response.setEndDateTime(event.getEndDateTime());

        response.setLocationType(event.getLocationType());
        response.setAddress(event.getAddress());
        response.setCity(event.getCity());

        // Capacity & pricing
        response.setPrice(event.getPrice());
        response.setCurrency(event.getCurrency());
        response.setCapacityTotal(event.getCapacityTotal());
        response.setMaxPerUser(event.getMaxPerUser());
        response.setBookingCutoffMinutes(event.getBookingCutoffMinutes());

        // Media
        response.setPhotos(event.getPhotos());
        response.setBannerImageUrl(event.getBannerImageUrl());

        // Status & rules
        response.setStatus(event.getStatus());

        response.setRefundEnabled(event.getRefundEnabled());
        response.setRefundPercent(event.getRefundPercent());
        response.setRequiresApproval(event.getRequiresApproval());

        // Ratings — null here; populate via toResponseWithRatings() if needed
        response.setAvgRating(null);
        response.setReviewsCount(null);

        // Audit
        response.setCreatedAt(event.getCreatedAt());
        response.setUpdatedAt(event.getUpdatedAt());

        return response;
    }

    /**
     * Full mapping that also includes derived rating data.
     * Call this from the service after fetching avgRating and reviewsCount
     * from EventRepository.
     */
    public static EventResponseDto toResponseWithRatings(Event event, Double avgRating, Long reviewsCount) {
        EventResponseDto response = toResponse(event);
        if (response == null) return null;
        response.setAvgRating(avgRating);
        response.setReviewsCount(reviewsCount);
        return response;
    }
}