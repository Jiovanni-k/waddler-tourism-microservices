package org.example.rest.reviews;

import jakarta.validation.Valid;
import org.example.rest.PagedResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ReviewController {

    private final ReviewService service;

    public ReviewController(ReviewService service) {
        this.service = service;
    }

    // ── Hotel Reviews ─────────────────────────────────────────────────────────

    @PostMapping("/hotels/{hotelId}/reviews")
    public ResponseEntity<ReviewResponseDto> addHotelReview(
            @PathVariable Long hotelId,
            @RequestParam Long reviewerUserId,  // TODO: take from security token
            @Valid @RequestBody ReviewRequestDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addHotelReview(hotelId, reviewerUserId, dto));
    }

    @GetMapping("/hotels/{hotelId}/reviews")
    public ResponseEntity<PagedResponse<ReviewResponseDto>> listHotelReviews(
            @PathVariable Long hotelId,
            @RequestParam(required = false) ReviewSort sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.listByHotel(hotelId, sort, pageable));
    }

    @GetMapping("/hotels/{hotelId}/reviews/summary")
    public ResponseEntity<ReviewSummaryResponseDto> hotelSummary(@PathVariable Long hotelId) {
        return ResponseEntity.ok(service.summary(ReviewTargetType.HOTEL, hotelId));
    }

    // ── Event Reviews ─────────────────────────────────────────────────────────

    @PostMapping("/events/{eventId}/reviews")
    public ResponseEntity<ReviewResponseDto> addEventReview(
            @PathVariable Long eventId,
            @RequestParam Long reviewerUserId,  // TODO: take from security token
            @Valid @RequestBody ReviewRequestDto dto
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addEventReview(eventId, reviewerUserId, dto));
    }

    @GetMapping("/events/{eventId}/reviews")
    public ResponseEntity<PagedResponse<ReviewResponseDto>> listEventReviews(
            @PathVariable Long eventId,
            @RequestParam(required = false) ReviewSort sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(service.listByEvent(eventId, sort, pageable));
    }

    @GetMapping("/events/{eventId}/reviews/summary")
    public ResponseEntity<ReviewSummaryResponseDto> eventSummary(@PathVariable Long eventId) {
        return ResponseEntity.ok(service.summary(ReviewTargetType.EVENT, eventId));
    }

    // ── Review Management ─────────────────────────────────────────────────────

    @PutMapping("/reviews/{reviewId}")
    public ResponseEntity<ReviewResponseDto> updateMyReview(
            @PathVariable Long reviewId,
            @RequestParam Long reviewerUserId,  // TODO: take from security token
            @Valid @RequestBody ReviewRequestDto dto
    ) {
        return ResponseEntity.ok(service.updateMyReview(reviewId, reviewerUserId, dto));
    }

    @DeleteMapping("/reviews/{reviewId}")
    public ResponseEntity<Void> deleteMyReview(
            @PathVariable Long reviewId,
            @RequestParam Long reviewerUserId   // TODO: take from security token
    ) {
        service.deleteMyReview(reviewId, reviewerUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reviews/{reviewId}/report")
    public ResponseEntity<ReviewResponseDto> report(
            @PathVariable Long reviewId,
            @RequestParam String reason
    ) {
        return ResponseEntity.ok(service.report(reviewId, reason));
    }

    // ── Admin ─────────────────────────────────────────────────────────────────

    @PatchMapping("/reviews/{reviewId}/hide")
    public ResponseEntity<ReviewResponseDto> hide(@PathVariable Long reviewId) {
        return ResponseEntity.ok(service.hide(reviewId));
    }

    @PatchMapping("/reviews/{reviewId}/publish")
    public ResponseEntity<ReviewResponseDto> publish(@PathVariable Long reviewId) {
        return ResponseEntity.ok(service.publish(reviewId));
    }
}