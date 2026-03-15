package org.example.rest;

import org.example.rest.booking.Booking;
import org.example.rest.booking.BookingRepository;
import org.example.rest.booking.BookingStatus;
import org.example.rest.booking.CancellationPolicyName;
import org.example.rest.event.*;
import org.example.rest.review.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Configuration
class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    CommandLineRunner initDatabase(
            EventRepository eventRepository,
            ReviewRepository reviewRepository,
            BookingRepository bookingRepository) {
        return args -> {

            // ── Events ────────────────────────────────────────────────────────

            if (eventRepository.count() == 0) {

                Event e1 = new Event();
                e1.setHotelId(1L);
                e1.setCreatedBy(10L);
                e1.setTitle("Cultural Night");
                e1.setDescription("Traditional music and local food.");
                e1.setCategory(EventCategory.CULTURE);
                e1.setAddress("Hotel Lobby, Bethlehem");
                e1.setCity("Bethlehem");
                e1.setLocationType(EventLocationType.HOTEL);
                e1.setStartDateTime(LocalDateTime.now().plusDays(3));
                e1.setEndDateTime(LocalDateTime.now().plusDays(3).plusHours(2));
                e1.setPrice(15L);
                e1.setCurrency("USD");
                e1.setCapacityTotal(50);
                e1.setMaxPerUser(5);
                e1.setBookingCutoffMinutes(120);
                e1.setStatus(EventStatus.PUBLISHED);

                Event e2 = new Event();
                e2.setHotelId(2L);
                e2.setCreatedBy(11L);
                e2.setTitle("Kids Workshop");
                e2.setDescription("Fun activities for kids.");
                e2.setCategory(EventCategory.KIDS);
                e2.setAddress("Main Street, Ramallah");
                e2.setCity("Ramallah");
                e2.setLocationType(EventLocationType.OUTSIDE);
                e2.setStartDateTime(LocalDateTime.now().plusDays(7));
                e2.setEndDateTime(LocalDateTime.now().plusDays(7).plusHours(3));
                e2.setPrice(0L);
                e2.setCurrency("USD");
                e2.setCapacityTotal(30);
                e2.setMaxPerUser(3);
                e2.setBookingCutoffMinutes(60);
                e2.setStatus(EventStatus.DRAFT);

                List<Event> savedEvents = eventRepository.saveAll(List.of(e1, e2));
                log.info("Loaded {} events", savedEvents.size());

            } else {
                log.info("Events already exist, skipping event seed");
            }

            // ── Reviews ───────────────────────────────────────────────────────

            if (reviewRepository.count() == 0) {

                List<Event> existingEvents = eventRepository.findAll();

                if (existingEvents.isEmpty()) {
                    log.warn("No events found, skipping review seed");
                    return;
                }

                Long firstEventId = existingEvents.get(0).getId();

                Review r1 = new Review();
                r1.setReviewerUserId(100L);
                r1.setTargetType(ReviewTargetType.HOTEL);
                r1.setTargetId(1L);
                r1.setRating(5);
                r1.setComment("Amazing hotel, very clean and great service!");
                r1.setStatus(ReviewStatus.PUBLISHED);
                r1.setPhotos(List.of("https://example.com/photo1.jpg"));

                Review r2 = new Review();
                r2.setReviewerUserId(101L);
                r2.setTargetType(ReviewTargetType.EVENT);
                r2.setTargetId(firstEventId);
                r2.setRating(4);
                r2.setComment("Nice event, but it started a bit late.");
                r2.setStatus(ReviewStatus.PUBLISHED);

                Review r3 = new Review();
                r3.setReviewerUserId(102L);
                r3.setTargetType(ReviewTargetType.HOTEL);
                r3.setTargetId(2L);
                r3.setRating(2);
                r3.setComment("Not great, noisy room.");
                r3.setStatus(ReviewStatus.HIDDEN);

                reviewRepository.saveAll(List.of(r1, r2, r3));
                log.info("Loaded 3 reviews");

            } else {
                log.info("Reviews already exist, skipping review seed");
            }

            // ── Bookings ──────────────────────────────────────────────────────

            if (bookingRepository.count() == 0) {

                Booking b1 = new Booking();
                b1.setUserId(100L);
                b1.setHotelId(1L);
                b1.setRoomTypeId(1L);
                b1.setNumberOfGuests(2);
                b1.setTotalPrice(300.00);
                b1.setCheckInDate(LocalDate.now().plusDays(14));
                b1.setCheckOutDate(LocalDate.now().plusDays(17));
                b1.setBookingDate(LocalDateTime.now().minusDays(2));
                b1.setStatus(BookingStatus.CONFIRMED);
                b1.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b1.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b1.setCancellationDaysBeforeCheckin(7);
                b1.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b2 = new Booking();
                b2.setUserId(101L);
                b2.setHotelId(2L);
                b2.setRoomTypeId(3L);
                b2.setNumberOfGuests(1);
                b2.setTotalPrice(150.00);
                b2.setCheckInDate(LocalDate.now().plusDays(10));
                b2.setCheckOutDate(LocalDate.now().plusDays(12));
                b2.setBookingDate(LocalDateTime.now().minusDays(1));
                b2.setStatus(BookingStatus.PENDING);
                b2.setCancellationPolicyName(CancellationPolicyName.MODERATE);
                b2.setCancellationPolicyDescription("50% refund if cancelled 5 or more days before check-in.");
                b2.setCancellationDaysBeforeCheckin(5);
                b2.setCancellationRefundPercentage(new BigDecimal("50.00"));

                Booking b3 = new Booking();
                b3.setUserId(102L);
                b3.setHotelId(1L);
                b3.setRoomTypeId(2L);
                b3.setNumberOfGuests(3);
                b3.setTotalPrice(500.00);
                b3.setCheckInDate(LocalDate.now().plusDays(2));
                b3.setCheckOutDate(LocalDate.now().plusDays(5));
                b3.setBookingDate(LocalDateTime.now().minusDays(5));
                b3.setStatus(BookingStatus.CANCELLED);
                b3.setCancellationPolicyName(CancellationPolicyName.STRICT);
                b3.setCancellationPolicyDescription("No refund if cancelled fewer than 10 days before check-in.");
                b3.setCancellationDaysBeforeCheckin(10);
                b3.setCancellationRefundPercentage(new BigDecimal("0.00"));
                b3.setRefundAmount(new BigDecimal("0.00"));

                Booking b4 = new Booking();
                b4.setUserId(103L);
                b4.setHotelId(2L);
                b4.setRoomTypeId(4L);
                b4.setNumberOfGuests(2);
                b4.setTotalPrice(200.00);
                b4.setCheckInDate(LocalDate.now().plusDays(20));
                b4.setCheckOutDate(LocalDate.now().plusDays(22));
                b4.setBookingDate(LocalDateTime.now().minusHours(3));
                b4.setStatus(BookingStatus.CONFIRMED);
                b4.setCancellationPolicyName(CancellationPolicyName.NON_REFUNDABLE);
                b4.setCancellationPolicyDescription("No refund under any circumstances.");
                b4.setCancellationDaysBeforeCheckin(0);
                b4.setCancellationRefundPercentage(new BigDecimal("0.00"));

                bookingRepository.saveAll(List.of(b1, b2, b3, b4));
                log.info("Loaded 4 bookings");

            } else {
                log.info("Bookings already exist, skipping booking seed");
            }
        };
    }
}