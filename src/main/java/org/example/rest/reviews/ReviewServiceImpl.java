package org.example.rest.reviews;

import org.example.rest.PagedResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewServiceImpl implements ReviewService {

    private static final Logger log = LoggerFactory.getLogger(ReviewServiceImpl.class);

    private final ReviewRepository repo;

    public ReviewServiceImpl(ReviewRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional
    public ReviewResponseDto addHotelReview(Long hotelId, Long reviewerUserId, ReviewRequestDto dto) {
        ensureCanReviewHotel(hotelId, reviewerUserId);
        return createForTarget(ReviewTargetType.HOTEL, hotelId, reviewerUserId, dto);
    }

    @Override
    @Transactional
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
        log.info("Created review id={} for {}:{}", saved.getId(), type, targetId);

        ReviewResponseDto out = ReviewMapper.toDto(saved);
        out.setCanEdit(true);
        return out;
    }

    @Override
    @Transactional
    public ReviewResponseDto updateMyReview(Long reviewId, Long reviewerUserId, ReviewRequestDto dto) {
        Review r = findOrThrow(reviewId);

        if (!r.getReviewerUserId().equals(reviewerUserId)) {
            throw new ReviewNotAllowedException("You can only update your own review");
        }
        if (r.getStatus() == ReviewStatus.HIDDEN) {
            throw new IllegalArgumentException("Cannot update a hidden review");
        }

        ReviewMapper.apply(dto, r);
        Review saved = repo.save(r);
        log.info("Updated review id={}", reviewId);

        ReviewResponseDto out = ReviewMapper.toDto(saved);
        out.setCanEdit(true);
        return out;
    }

    @Override
    @Transactional
    public void deleteMyReview(Long reviewId, Long reviewerUserId) {
        Review r = findOrThrow(reviewId);
        if (!r.getReviewerUserId().equals(reviewerUserId)) {
            throw new ReviewNotAllowedException("You can only delete your own review");
        }
        repo.delete(r);
        log.info("Deleted review id={}", reviewId);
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

        Specification<Review> spec = Specification
                .where(ReviewSpecifications.target(type, targetId))
                .and(ReviewSpecifications.status(ReviewStatus.PUBLISHED));

        Page<Review> page = repo.findAll(spec, effective);

        return new PagedResponse<>(
                page.map(ReviewMapper::toDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    private Pageable applySort(ReviewSort sort, Pageable pageable) {
        if (sort == null) return pageable;

        Sort s = switch (sort) {
            case NEWEST  -> Sort.by("createdAt").descending();
            case OLDEST  -> Sort.by("createdAt").ascending();
            case HIGHEST -> Sort.by("rating").descending().and(Sort.by("createdAt").descending());
            case LOWEST  -> Sort.by("rating").ascending().and(Sort.by("createdAt").descending());
        };

        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), s);
    }

    /*
    The goal for ReviewSummaryResponseDto: Get the rating summary for a hotel or event —
    things like average rating, total reviews, and how many people gave 1 star, 2 stars, etc.
     */
    @Override
    public ReviewSummaryResponseDto summary(ReviewTargetType type, Long targetId) {
        // Uses DB-level aggregation via repository queries — no in-memory loading
        long count = repo.countByTargetTypeAndTargetIdAndStatus(type, targetId, ReviewStatus.PUBLISHED);

        // Per-rating breakdown using individual counts from DB
        /*
        Loops through ratings 1 to 5 and for each one asks the DB: "how many reviews gave exactly this rating?"
        Result looks like: { 1 → 2, 2 → 3, 3 → 5, 4 → 12, 5 → 20 }
         */
        Map<Integer, Long> breakdown = new HashMap<>();
        for (int i = 1; i <= 5; i++) {
            breakdown.put(i, repo.countByTargetTypeAndTargetIdAndStatusAndRating(type, targetId, ReviewStatus.PUBLISHED, i));
        }

        // Weighted average from breakdown — no full table scan
        double avg = 0.0;
        if (count > 0) {
            long weightedSum = breakdown.entrySet().stream()
                    .mapToLong(e -> (long) e.getKey() * e.getValue())
                    .sum();
            avg = (double) weightedSum / count;
        }

        return new ReviewSummaryResponseDto(avg, count, breakdown);
    }

    @Override
    @Transactional
    public ReviewResponseDto hide(Long reviewId) {
        Review r = findOrThrow(reviewId);
        r.setStatus(ReviewStatus.HIDDEN);
        log.info("Hidden review id={}", reviewId);
        return ReviewMapper.toDto(repo.save(r));
    }

    @Override
    @Transactional
    public ReviewResponseDto publish(Long reviewId) {
        Review r = findOrThrow(reviewId);
        r.setStatus(ReviewStatus.PUBLISHED);
        log.info("Published review id={}", reviewId);
        return ReviewMapper.toDto(repo.save(r));
    }

    @Override
    @Transactional
    public ReviewResponseDto report(Long reviewId, String reason) {
        Review r = findOrThrow(reviewId);
        r.setStatus(ReviewStatus.REPORTED);
        // TODO: store reason in a separate ReportedReview table
        log.info("Reported review id={} reason={}", reviewId, reason);
        return ReviewMapper.toDto(repo.save(r));
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private Review findOrThrow(Long reviewId) {
        return repo.findById(reviewId)
                .orElseThrow(() -> new ReviewNotFoundException(reviewId));
    }

    /**
     * TODO integrate Booking module:
     * - user must have a CONFIRMED booking for this hotel
     * - checkout date must have passed
     */
    private void ensureCanReviewHotel(Long hotelId, Long userId) {
        // throw new ReviewNotAllowedException("No finished confirmed booking for this hotel");
    }

    /**
     * TODO integrate Event reservations module:
     * - user must have a CONFIRMED reservation
     * - event must have ended
     */
    private void ensureCanReviewEvent(Long eventId, Long userId) {
        // throw new ReviewNotAllowedException("No confirmed reservation or event not ended");
    }
}