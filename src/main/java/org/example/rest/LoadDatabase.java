package org.example.rest;

import org.example.rest.events.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    CommandLineRunner initEvents(EventRepository eventRepository) {
        return args -> {

            if (eventRepository.count() > 0) {
                log.info("Database already initialized (events exist), skipping events load");
                return;
            }

            List<Event> events = new ArrayList<>();

            Event e1 = new Event();
            e1.setHotelId(1L);
            e1.setCreatedBy(10L);
            e1.setTitle("Cultural Night");
            e1.setDescription("Traditional music and local food.");
            e1.setCategory(EventCategory.CULTURE);
            e1.setCity("Bethlehem");
            e1.setTimezone("+02:00");
            e1.setLocationType(EventLocationType.HOTEL);
            e1.setStartDateTime(OffsetDateTime.now().plusDays(3));
            e1.setEndDateTime(OffsetDateTime.now().plusDays(3).plusHours(2));
            e1.setPrice(new BigDecimal("15.00"));
            e1.setCurrency("USD");
            e1.setCapacityTotal(50);
            e1.setMaxPerUser(5);
            e1.setBookingCutoffMinutes(120);
            e1.setStatus(EventStatus.PUBLISHED);
            events.add(e1);

            Event e2 = new Event();
            e2.setHotelId(2L);
            e2.setCreatedBy(11L);
            e2.setTitle("Kids Workshop");
            e2.setDescription("Fun activities for kids.");
            e2.setCategory(EventCategory.KIDS);
            e2.setCity("Ramallah");
            e2.setTimezone("+02:00");
            e2.setLocationType(EventLocationType.OUTSIDE);
            e2.setAddress("Main Street, Ramallah");
            e2.setStartDateTime(OffsetDateTime.now().plusDays(7));
            e2.setEndDateTime(OffsetDateTime.now().plusDays(7).plusHours(3));
            e2.setPrice(new BigDecimal("0.00"));
            e2.setCurrency("USD");
            e2.setCapacityTotal(30);
            e2.setMaxPerUser(3);
            e2.setBookingCutoffMinutes(60);
            e2.setStatus(EventStatus.DRAFT);
            events.add(e2);

            eventRepository.saveAll(events);

            log.info("Loaded {} events", events.size());
        };
    }
}