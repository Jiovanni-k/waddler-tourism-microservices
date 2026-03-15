package org.example.rest;

import org.example.rest.event.*;
import org.example.rest.review.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    CommandLineRunner initDatabase(EventRepository eventRepository, ReviewRepository reviewRepository) {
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
                r1.setTargetId(1L);  // HOTEL review — no FK constraint to events table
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
                r3.setTargetId(2L);  // HOTEL review — no FK constraint to events table
                r3.setRating(2);
                r3.setComment("Not great, noisy room.");
                r3.setStatus(ReviewStatus.HIDDEN);

                reviewRepository.saveAll(List.of(r1, r2, r3));
                log.info("Loaded 3 reviews");

            } else {
                log.info("Reviews already exist, skipping review seed");
            }
        };
    }
}