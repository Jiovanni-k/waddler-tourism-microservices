package org.example.rest.reviews;

import jakarta.validation.Valid;
import org.example.rest.PagedResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    // HOTEL
    @PostMapping("/hotels/{hotelId}/reviews")
    public ReviewResponseDto addHotelReview(
            @PathVariable Long hotelId,
            @RequestParam Long reviewerUserId, // later: take from token
            @Valid @RequestBody ReviewRequestDto dto
    ) {
        return service.addHotelReview(hotelId, reviewerUserId, dto);
    }

    @GetMapping("/hotels/{hotelId}/reviews")
    public PagedResponse<ReviewResponseDto> listHotelReviews(
            @PathVariable Long hotelId,
            @RequestParam(required = false) ReviewSort sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return service.listByHotel(hotelId, sort, pageable);
    }

    @GetMapping("/hotels/{hotelId}/reviews/summary")
    public ReviewSummaryResponseDto hotelSummary(@PathVariable Long hotelId) {
        return service.summary(ReviewTargetType.HOTEL, hotelId);
    }

    // EVENT
    @PostMapping("/events/{eventId}/reviews")
    public ReviewResponseDto addEventReview(
            @PathVariable Long eventId,
            @RequestParam Long reviewerUserId,
            @Valid @RequestBody ReviewRequestDto dto
    ) {
        return service.addEventReview(eventId, reviewerUserId, dto);
    }

    @GetMapping("/events/{eventId}/reviews")
    public PagedResponse<ReviewResponseDto> listEventReviews(
            @PathVariable Long eventId,
            @RequestParam(required = false) ReviewSort sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return service.listByEvent(eventId, sort, pageable);
    }

    @GetMapping("/events/{eventId}/reviews/summary")
    public ReviewSummaryResponseDto eventSummary(@PathVariable Long eventId) {
        return service.summary(ReviewTargetType.EVENT, eventId);
    }

    @PutMapping("/reviews/{reviewId}")
    public ReviewResponseDto updateMyReview(
            @PathVariable Long reviewId,
            @RequestParam Long reviewerUserId,
            @Valid @RequestBody ReviewRequestDto dto
    ) {
        return service.updateMyReview(reviewId, reviewerUserId, dto);
    }

    @DeleteMapping("/reviews/{reviewId}")
    public void deleteMyReview(
            @PathVariable Long reviewId,
            @RequestParam Long reviewerUserId
    ) {
        service.deleteMyReview(reviewId, reviewerUserId);
    }

    @PostMapping("/reviews/{reviewId}/report")
    public ReviewResponseDto report(
            @PathVariable Long reviewId,
            @RequestParam String reason
    ) {
        return service.report(reviewId, reason);
    }

    @PatchMapping("/reviews/{reviewId}/hide")
    public ReviewResponseDto hide(@PathVariable Long reviewId) {
        return service.hide(reviewId);
    }

    @PatchMapping("/reviews/{reviewId}/publish")
    public ReviewResponseDto publish(@PathVariable Long reviewId) {
        return service.publish(reviewId);
    }
}