package org.example.rest.review;

import org.example.rest.PagedResponse;
import org.example.rest.booking.BookingRepository;
import org.example.rest.eventreservation.EventReservationRepository;
import org.example.rest.security.user.AppUser;
import org.example.rest.security.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository repository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private EventReservationRepository eventReservationRepository;

    @InjectMocks
    private ReviewServiceImpl service;

    private AppUser reviewer;
    private Review review;
    private ReviewRequestDto requestDto;

    @BeforeEach
    void setUp() {
        reviewer = new AppUser();
        reviewer.setId(100L);
        reviewer.setEmail("reviewer@example.com");

        review = new Review();
        review.setId(1L);
        review.setReviewer(reviewer);
        review.setTargetType(ReviewTargetType.HOTEL);
        review.setTargetId(1L);
        review.setRating(5);
        review.setComment("Excellent service and comfortable rooms");
        review.setStatus(ReviewStatus.PUBLISHED);
        review.setCreatedAt(LocalDateTime.now());

        requestDto = new ReviewRequestDto();
        requestDto.setRating(5);
        requestDto.setComment("Excellent service and comfortable rooms");
    }

    @Test
    void testAddHotelReview_Success() {
        Long hotelId = 1L;
        Long userId = 100L;

        when(bookingRepository.existsCompletedBookingByUserAndHotel(userId, hotelId))
                .thenReturn(true);
        when(repository.existsByReviewerUserIdAndTargetTypeAndTargetId(
                userId, ReviewTargetType.HOTEL, hotelId))
                .thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(reviewer));
        when(repository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDto result = service.addHotelReview(hotelId, userId, requestDto);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Review.class));
        verify(bookingRepository, times(1)).existsCompletedBookingByUserAndHotel(userId, hotelId);
    }

    @Test
    void testAddHotelReview_NoCompletedBooking() {
        Long hotelId = 1L;
        Long userId = 100L;

        when(bookingRepository.existsCompletedBookingByUserAndHotel(userId, hotelId))
                .thenReturn(false);

        assertThrows(ReviewNotEligibleException.class,
                () -> service.addHotelReview(hotelId, userId, requestDto));

        verify(repository, never()).save(any());
    }

    @Test
    void testAddHotelReview_AlreadyReviewed() {
        Long hotelId = 1L;
        Long userId = 100L;

        when(bookingRepository.existsCompletedBookingByUserAndHotel(userId, hotelId))
                .thenReturn(true);
        when(repository.existsByReviewerUserIdAndTargetTypeAndTargetId(
                userId, ReviewTargetType.HOTEL, hotelId))
                .thenReturn(true);

        assertThrows(AlreadyReviewedException.class,
                () -> service.addHotelReview(hotelId, userId, requestDto));

        verify(repository, never()).save(any());
    }

    @Test
    void testAddHotelReview_UserNotFound() {
        Long hotelId = 1L;
        Long userId = 999L;

        when(bookingRepository.existsCompletedBookingByUserAndHotel(userId, hotelId))
                .thenReturn(true);
        when(repository.existsByReviewerUserIdAndTargetTypeAndTargetId(
                userId, ReviewTargetType.HOTEL, hotelId))
                .thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> service.addHotelReview(hotelId, userId, requestDto));

        verify(repository, never()).save(any());
    }

    @Test
    void testAddEventReview_Success() {
        Long eventId = 1L;
        Long userId = 100L;

        when(eventReservationRepository.existsAttendedReservationByUserAndEvent(userId, eventId))
                .thenReturn(true);
        when(repository.existsByReviewerUserIdAndTargetTypeAndTargetId(
                userId, ReviewTargetType.EVENT, eventId))
                .thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(reviewer));
        when(repository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDto result = service.addEventReview(eventId, userId, requestDto);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Review.class));
    }

    @Test
    void testAddEventReview_NotAttended() {
        Long eventId = 1L;
        Long userId = 100L;

        when(eventReservationRepository.existsAttendedReservationByUserAndEvent(userId, eventId))
                .thenReturn(false);

        assertThrows(ReviewNotEligibleException.class,
                () -> service.addEventReview(eventId, userId, requestDto));

        verify(repository, never()).save(any());
    }

    @Test
    void testUpdateMyReview_Success() {
        Long reviewId = 1L;
        Long userId = 100L;

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));
        when(repository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDto result = service.updateMyReview(reviewId, userId, requestDto);

        assertNotNull(result);
        verify(repository, times(1)).save(any(Review.class));
    }

    @Test
    void testUpdateMyReview_NotOwner() {
        Long reviewId = 1L;
        Long differentUserId = 999L;

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));

        assertThrows(ReviewNotAllowedException.class,
                () -> service.updateMyReview(reviewId, differentUserId, requestDto));

        verify(repository, never()).save(any());
    }

    @Test
    void testUpdateMyReview_HiddenReview() {
        Long reviewId = 1L;
        Long userId = 100L;

        review.setStatus(ReviewStatus.HIDDEN);

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));

        assertThrows(ReviewNotAllowedException.class,
                () -> service.updateMyReview(reviewId, userId, requestDto));

        verify(repository, never()).save(any());
    }

    @Test
    void testUpdateMyReview_NotFound() {
        Long reviewId = 999L;
        Long userId = 100L;

        when(repository.findById(reviewId)).thenReturn(Optional.empty());

        assertThrows(ReviewNotFoundException.class,
                () -> service.updateMyReview(reviewId, userId, requestDto));
    }

    @Test
    void testDeleteMyReview_Success() {
        Long reviewId = 1L;
        Long userId = 100L;

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));

        service.deleteMyReview(reviewId, userId);

        verify(repository, times(1)).delete(any(Review.class));
    }

    @Test
    void testDeleteMyReview_NotOwner() {
        Long reviewId = 1L;
        Long differentUserId = 999L;

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));

        assertThrows(ReviewNotAllowedException.class,
                () -> service.deleteMyReview(reviewId, differentUserId));

        verify(repository, never()).delete(any(Review.class));
    }

    @Test
    void testDeleteMyReview_NotFound() {
        Long reviewId = 999L;
        Long userId = 100L;

        when(repository.findById(reviewId)).thenReturn(Optional.empty());

        assertThrows(ReviewNotFoundException.class,
                () -> service.deleteMyReview(reviewId, userId));
    }

    @Test
    void testListByHotel_Success() {
        Long hotelId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Page<Review> page = new PageImpl<>(List.of(review), pageable, 1);

        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        PagedResponse<ReviewResponseDto> result = service.listByHotel(hotelId, ReviewSort.NEWEST, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
    }

    @Test
    void testListByHotel_Empty() {
        Long hotelId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Page<Review> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(emptyPage);

        PagedResponse<ReviewResponseDto> result = service.listByHotel(hotelId, ReviewSort.NEWEST, pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());
    }

    @Test
    void testListByHotel_WithDifferentSorts() {
        Long hotelId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Page<Review> page = new PageImpl<>(List.of(review), pageable, 1);

        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // Test NEWEST
        service.listByHotel(hotelId, ReviewSort.NEWEST, pageable);
        // Test OLDEST
        service.listByHotel(hotelId, ReviewSort.OLDEST, pageable);
        // Test HIGHEST
        service.listByHotel(hotelId, ReviewSort.HIGHEST, pageable);
        // Test LOWEST
        service.listByHotel(hotelId, ReviewSort.LOWEST, pageable);

        verify(repository, times(4)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void testListByEvent_Success() {
        Long eventId = 1L;
        Pageable pageable = PageRequest.of(0, 10);
        Page<Review> page = new PageImpl<>(List.of(review), pageable, 1);

        when(repository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        PagedResponse<ReviewResponseDto> result = service.listByEvent(eventId, ReviewSort.NEWEST, pageable);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void testSummary_Success() {
        Long targetId = 1L;
        ReviewTargetType type = ReviewTargetType.HOTEL;

        when(repository.countByTargetTypeAndTargetIdAndStatus(type, targetId, ReviewStatus.PUBLISHED))
                .thenReturn(5L);
        when(repository.countByTargetTypeAndTargetIdAndStatusAndRating(type, targetId, ReviewStatus.PUBLISHED, 5))
                .thenReturn(3L);
        when(repository.countByTargetTypeAndTargetIdAndStatusAndRating(type, targetId, ReviewStatus.PUBLISHED, 4))
                .thenReturn(2L);
        when(repository.countByTargetTypeAndTargetIdAndStatusAndRating(type, targetId, ReviewStatus.PUBLISHED, 3))
                .thenReturn(0L);
        when(repository.countByTargetTypeAndTargetIdAndStatusAndRating(type, targetId, ReviewStatus.PUBLISHED, 2))
                .thenReturn(0L);
        when(repository.countByTargetTypeAndTargetIdAndStatusAndRating(type, targetId, ReviewStatus.PUBLISHED, 1))
                .thenReturn(0L);

        ReviewSummaryResponseDto result = service.summary(type, targetId);

        assertNotNull(result);
        assertEquals(5L, result.getCount());
        assertEquals(4.6, result.getAvgRating(), 0.1); // (3*5 + 2*4) / 5 = 4.6
    }

    @Test
    void testSummary_NoReviews() {
        Long targetId = 1L;
        ReviewTargetType type = ReviewTargetType.EVENT;

        when(repository.countByTargetTypeAndTargetIdAndStatus(type, targetId, ReviewStatus.PUBLISHED))
                .thenReturn(0L);
        for (int i = 1; i <= 5; i++) {
            when(repository.countByTargetTypeAndTargetIdAndStatusAndRating(type, targetId, ReviewStatus.PUBLISHED, i))
                    .thenReturn(0L);
        }

        ReviewSummaryResponseDto result = service.summary(type, targetId);

        assertNotNull(result);
        assertEquals(0L, result.getCount());
        assertEquals(0.0, result.getAvgRating());
    }

    @Test
    void testHide_Success() {
        Long reviewId = 1L;

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));
        when(repository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDto result = service.hide(reviewId);

        assertNotNull(result);
        assertEquals(ReviewStatus.HIDDEN, review.getStatus());
        verify(repository, times(1)).save(any(Review.class));
    }

    @Test
    void testHide_NotFound() {
        Long reviewId = 999L;

        when(repository.findById(reviewId)).thenReturn(Optional.empty());

        assertThrows(ReviewNotFoundException.class,
                () -> service.hide(reviewId));
    }

    @Test
    void testPublish_Success() {
        Long reviewId = 1L;

        review.setStatus(ReviewStatus.REPORTED);

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));
        when(repository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDto result = service.publish(reviewId);

        assertNotNull(result);
        assertEquals(ReviewStatus.PUBLISHED, review.getStatus());
        verify(repository, times(1)).save(any(Review.class));
    }

    @Test
    void testReport_Success() {
        Long reviewId = 1L;
        String reason = "Inappropriate content";

        when(repository.findById(reviewId)).thenReturn(Optional.of(review));
        when(repository.save(any(Review.class))).thenReturn(review);

        ReviewResponseDto result = service.report(reviewId, reason);

        assertNotNull(result);
        assertEquals(ReviewStatus.REPORTED, review.getStatus());
        verify(repository, times(1)).save(any(Review.class));
    }

    @Test
    void testReport_NotFound() {
        Long reviewId = 999L;
        String reason = "Spam";

        when(repository.findById(reviewId)).thenReturn(Optional.empty());

        assertThrows(ReviewNotFoundException.class,
                () -> service.report(reviewId, reason));
    }
}
