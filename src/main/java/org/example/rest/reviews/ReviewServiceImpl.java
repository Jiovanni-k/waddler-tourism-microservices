package org.example.rest.reviews;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.example.rest.PagedResponse;

import java.util.HashMap;
import java.util.Map;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository repo;

    public ReviewServiceImpl(ReviewRepository repo) {
        this.repo = repo;
    }

    @Override
    public ReviewResponseDto addHotelReview(Long hotelId, Long reviewerUserId, ReviewRequestDto dto) {
        ensureCanReviewHotel(hotelId, reviewerUserId);
        return createForTarget(ReviewTargetType.HOTEL, hotelId, reviewerUserId, dto);
    }

    @Override
    public ReviewResponseDto addEventReview(Long eventId, Long reviewerUserId, ReviewRequestDto dto) {
        ensureCanReviewEvent(eventId, reviewerUserId);
        return createForTarget(ReviewTargetType.EVENT, eventId, reviewerUserId, dto);
    }

    private ReviewResponseDto createForTarget(ReviewTargetType type, Long targetId, Long reviewerUserId, ReviewRequestDto dto) {
        if (repo.existsByReviewerUserIdAndTargetTypeAndTargetId(reviewerUserId, type, targetId)) {
            throw new AlreadyReviewedException();
        }

        Review r = ReviewMapper.toEntity(dto);
        r.setReviewerUserId(reviewerUserId);
        r.setTargetType(type);
        r.setTargetId(targetId);

        Review saved = repo.save(r);
        ReviewResponseDto out = ReviewMapper.toDto(saved);
        out.setCanEdit(true);
        return out;
    }

    @Override
    public ReviewResponseDto updateMyReview(Long reviewId, Long reviewerUserId, ReviewRequestDto dto) {
        Review r = repo.findById(reviewId).orElseThrow(() -> new ReviewNotFoundException(reviewId));
        if (!r.getReviewerUserId().equals(reviewerUserId)) {
            throw new ReviewNotAllowedException("You can only update your own review");
        }

        if (r.getStatus() == ReviewStatus.HIDDEN) {
            throw new IllegalArgumentException("Cannot update a hidden review");
        }

        ReviewMapper.apply(dto, r);
        Review saved = repo.save(r);

        ReviewResponseDto out = ReviewMapper.toDto(saved);
        out.setCanEdit(true);
        return out;
    }

    @Override
    public void deleteMyReview(Long reviewId, Long reviewerUserId) {
        Review r = repo.findById(reviewId).orElseThrow(() -> new ReviewNotFoundException(reviewId));
        if (!r.getReviewerUserId().equals(reviewerUserId)) {
            throw new ReviewNotAllowedException("You can only delete your own review");
        }
        repo.delete(r);
    }

    @Override
    public PagedResponse<ReviewResponseDto> listByHotel(Long hotelId, ReviewSort sort, Pageable pageable) {
        return listByTarget(ReviewTargetType.HOTEL, hotelId, sort, pageable);
    }

    @Override
    public PagedResponse<ReviewResponseDto> listByEvent(Long eventId, ReviewSort sort, Pageable pageable) {
        return listByTarget(ReviewTargetType.EVENT, eventId, sort, pageable);
    }

    private PagedResponse<ReviewResponseDto> listByTarget(ReviewTargetType type, Long targetId, ReviewSort sort, Pageable pageable) {
        Pageable effective = applySort(sort, pageable);

        Specification<Review> spec = Specification.where(ReviewSpecifications.target(type, targetId))
                .and(ReviewSpecifications.status(ReviewStatus.PUBLISHED));

        Page<Review> page = repo.findAll(spec, effective);
        Page<ReviewResponseDto> dtoPage = page.map(ReviewMapper::toDto);

        return new PagedResponse<>(
                dtoPage.getContent(),
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.isLast()
        );
    }

    private Pageable applySort(ReviewSort sort, Pageable pageable) {
        if (sort == null) return pageable;

        Sort s = switch (sort) {
            case NEWEST -> Sort.by("createdAt").descending();
            case OLDEST -> Sort.by("createdAt").ascending();
            case HIGHEST -> Sort.by("rating").descending().and(Sort.by("createdAt").descending());
            case LOWEST -> Sort.by("rating").ascending().and(Sort.by("createdAt").descending());
        };

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), s);
    }

    @Override
    public ReviewSummaryResponseDto summary(ReviewTargetType type, Long targetId) {
        // simplest way: load counts by rating using filtering in memory (OK for small scale)
        Specification<Review> spec = Specification.where(ReviewSpecifications.target(type, targetId))
                .and(ReviewSpecifications.status(ReviewStatus.PUBLISHED));

        var all = repo.findAll(spec);

        long count = all.size();
        double avg = all.stream().mapToInt(Review::getRating).average().orElse(0.0);

        Map<Integer, Long> breakdown = new HashMap<>();
        for (int i = 1; i <= 5; i++) breakdown.put(i, 0L);
        all.forEach(r -> breakdown.put(r.getRating(), breakdown.getOrDefault(r.getRating(), 0L) + 1));

        return new ReviewSummaryResponseDto(avg, count, breakdown);
    }

    @Override
    public ReviewResponseDto hide(Long reviewId) {
        Review r = repo.findById(reviewId).orElseThrow(() -> new ReviewNotFoundException(reviewId));
        r.setStatus(ReviewStatus.HIDDEN);
        return ReviewMapper.toDto(repo.save(r));
    }

    @Override
    public ReviewResponseDto publish(Long reviewId) {
        Review r = repo.findById(reviewId).orElseThrow(() -> new ReviewNotFoundException(reviewId));
        r.setStatus(ReviewStatus.PUBLISHED);
        return ReviewMapper.toDto(repo.save(r));
    }

    @Override
    public ReviewResponseDto report(Long reviewId, String reason) {
        Review r = repo.findById(reviewId).orElseThrow(() -> new ReviewNotFoundException(reviewId));
        r.setStatus(ReviewStatus.REPORTED);
        // reason can be stored in another table later; for now ignore or log it
        return ReviewMapper.toDto(repo.save(r));
    }

    /**
     * TODO integrate Booking module:
     * - user must have CONFIRMED booking
     * - checkout date passed
     */
    private void ensureCanReviewHotel(Long hotelId, Long userId) {
        // TODO call BookingRepository or BookingService
        // throw new ReviewNotAllowedException("No finished confirmed booking for this hotel");
    }

    /**
     * TODO integrate Event reservations module:
     * - user must have CONFIRMED reservation
     * - event ended
     */
    private void ensureCanReviewEvent(Long eventId, Long userId) {
        // TODO call EventReservationRepository/Service
        // throw new ReviewNotAllowedException("No confirmed reservation or event not ended");
    }
}