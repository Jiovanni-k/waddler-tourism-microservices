package org.example.rest.events;

public final class EventMapper {

    private EventMapper() {}

    public static Event toEntity(EventRequestDto request) {
        if (request == null) return null;
        Event event = new Event();
        applyChanges(request, event);
        return event;
    }

    public static void applyChanges(EventRequestDto request, Event event) {
        if (request == null || event == null) return;

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setTags(request.getTags());

        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setLocationType(request.getLocationType());
        event.setAddress(request.getAddress());
        event.setCity(request.getCity());

        event.setPrice(request.getPrice());
        event.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");
        event.setCapacityTotal(request.getCapacityTotal());
        event.setMaxPerUser(request.getMaxPerUser() != null ? request.getMaxPerUser() : 1);
        event.setBookingCutoffMinutes(request.getBookingCutoffMinutes() != null ? request.getBookingCutoffMinutes() : 60);

        event.setPhotos(request.getPhotos());
        event.setBannerImageUrl(request.getBannerImageUrl());

        event.setRefundEnabled(request.getRefundEnabled() != null ? request.getRefundEnabled() : false);
        event.setRefundPercent(request.getRefundPercent());
        event.setRequiresApproval(request.getRequiresApproval() != null ? request.getRequiresApproval() : false);
    }

    public static EventResponseDto toResponse(Event event) {
        if (event == null) return null;

        EventResponseDto response = new EventResponseDto();

        response.setId(event.getId());
        response.setHotelId(event.getHotelId());
        response.setCreatedBy(event.getCreatedBy());

        response.setTitle(event.getTitle());
        response.setDescription(event.getDescription());
        response.setCategory(event.getCategory());
        response.setTags(event.getTags());

        response.setStartDateTime(event.getStartDateTime());
        response.setEndDateTime(event.getEndDateTime());
        response.setLocationType(event.getLocationType());
        response.setAddress(event.getAddress());
        response.setCity(event.getCity());

        response.setPrice(event.getPrice());
        response.setCurrency(event.getCurrency());
        response.setCapacityTotal(event.getCapacityTotal());
        response.setMaxPerUser(event.getMaxPerUser());
        response.setBookingCutoffMinutes(event.getBookingCutoffMinutes());

        response.setPhotos(event.getPhotos());
        response.setBannerImageUrl(event.getBannerImageUrl());

        response.setStatus(event.getStatus());
        response.setRefundEnabled(event.getRefundEnabled());
        response.setRefundPercent(event.getRefundPercent());
        response.setRequiresApproval(event.getRequiresApproval());

        response.setAvgRating(null);
        response.setReviewsCount(null);

        response.setCreatedAt(event.getCreatedAt());
        response.setUpdatedAt(event.getUpdatedAt());

        if (event.getEventReservations() != null && !event.getEventReservations().isEmpty()) {
            response.setEventReservations(event.getEventReservations());
        }

        return response;
    }

    public static EventResponseDto toResponseWithRatings(Event event, Double avgRating, Long reviewsCount) {
        EventResponseDto response = toResponse(event);
        if (response == null) return null;
        response.setAvgRating(avgRating);
        response.setReviewsCount(reviewsCount);
        return response;
    }
}