package org.example.rest;

import org.example.rest.booking.Booking;
import org.example.rest.booking.BookingRepository;
import org.example.rest.booking.BookingStatus;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.event.*;
import org.example.rest.eventreservation.*;
import org.example.rest.hotel.Hotel;
import org.example.rest.hotel.HotelRepository;
import org.example.rest.hotel.HotelStatus;
import org.example.rest.payment.Payment;
import org.example.rest.payment.PaymentMethod;
import org.example.rest.payment.PaymentRepository;
import org.example.rest.payment.PaymentStatus;
import org.example.rest.payment.refund.Refund;
import org.example.rest.payment.refund.RefundRepository;
import org.example.rest.payment.refund.RefundStatus;
import org.example.rest.review.*;
import org.example.rest.tablereservation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    CommandLineRunner initHotels(HotelRepository hotelRepository) {
        return args -> {

            if (hotelRepository.count() > 0) {
                log.info("Database already initialized (hotels exist), skipping hotels load");
                return;
            }

            List<Hotel> hotels = new ArrayList<>();

            hotels.add(Hotel.builder()
                    .name("Grand Palace Nablus")
                    .description("A luxury hotel in the heart of Nablus with stunning mountain views.")
                    .historicalBackground("Built on the site of an ancient caravanserai dating back to the Ottoman era.")
                    .address("1 Al-Najah Street, Nablus")
                    .city("Nablus")
                    .region("West Bank")
                    .starRating(5)
                    .phoneNumber("+970-9-2341234")
                    .email("info@grandpalacenablus.ps")
                    .websiteUrl("https://grandpalacenablus.ps")
                    .coverImageUrl("https://example.com/hotels/nablus1.jpg")
                    .managerId(1L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Ramallah City Hotel")
                    .description("A modern hotel in central Ramallah, perfect for business and leisure travelers.")
                    .historicalBackground("Located in the modern downtown district, close to cultural landmarks.")
                    .address("15 Al-Manara Square, Ramallah")
                    .city("Ramallah")
                    .region("West Bank")
                    .starRating(4)
                    .phoneNumber("+970-2-2981234")
                    .email("stay@ramallahcityhotel.ps")
                    .coverImageUrl("https://example.com/hotels/ramallah1.jpg")
                    .managerId(2L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Bethlehem Star Inn")
                    .description("A charming boutique hotel steps away from the Church of the Nativity.")
                    .historicalBackground("The building dates back to the early 1900s, originally a merchant's house.")
                    .address("Manger Square, Bethlehem")
                    .city("Bethlehem")
                    .region("West Bank")
                    .starRating(3)
                    .phoneNumber("+970-2-2741234")
                    .email("info@bethlehemstarinn.ps")
                    .coverImageUrl("https://example.com/hotels/bethlehem1.jpg")
                    .managerId(3L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Jerusalem Heritage Hotel")
                    .description("Experience the magic of Jerusalem with a stay in our heritage property.")
                    .historicalBackground("A restored 19th-century Ottoman-era building in the heart of the Old City.")
                    .address("12 Christian Quarter Road, Jerusalem")
                    .city("Jerusalem")
                    .region("West Bank")
                    .starRating(4)
                    .phoneNumber("+970-2-6271234")
                    .email("heritage@jerusalemhotel.ps")
                    .coverImageUrl("https://example.com/hotels/jerusalem1.jpg")
                    .managerId(1L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Hebron Hills Resort")
                    .description("Escape to the tranquil hills of Hebron — ideal for nature lovers.")
                    .historicalBackground("Surrounded by centuries-old olive groves with breathtaking valley views.")
                    .address("Old City Road, Hebron")
                    .city("Hebron")
                    .region("West Bank")
                    .starRating(3)
                    .phoneNumber("+970-2-2221234")
                    .email("info@hebronhillsresort.ps")
                    .coverImageUrl("https://example.com/hotels/hebron1.jpg")
                    .managerId(4L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Jericho Oasis Hotel")
                    .description("A serene retreat in the world's oldest city, featuring lush gardens and a large pool.")
                    .historicalBackground("Jericho has been continuously inhabited for over 10,000 years.")
                    .address("Ein Al-Sultan Road, Jericho")
                    .city("Jericho")
                    .region("West Bank")
                    .starRating(4)
                    .phoneNumber("+970-2-2321234")
                    .email("oasis@jerichohotel.ps")
                    .coverImageUrl("https://example.com/hotels/jericho1.jpg")
                    .managerId(2L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Jenin Cultural Lodge")
                    .description("A cozy lodge celebrating Jenin's rich cultural and artistic heritage.")
                    .historicalBackground("Jenin is known for its famous Freedom Theatre and vibrant arts scene.")
                    .address("22 Freedom Theatre Street, Jenin")
                    .city("Jenin")
                    .region("West Bank")
                    .starRating(2)
                    .phoneNumber("+970-4-2501234")
                    .email("lodge@jenincultural.ps")
                    .coverImageUrl("https://example.com/hotels/jenin1.jpg")
                    .managerId(5L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Tulkarm Garden Hotel")
                    .description("A comfortable mid-range hotel surrounded by citrus groves.")
                    .historicalBackground("Tulkarm is historically known as the Bride of the West Bank for its greenery.")
                    .address("5 Garden Street, Tulkarm")
                    .city("Tulkarm")
                    .region("West Bank")
                    .starRating(3)
                    .phoneNumber("+970-9-2671234")
                    .email("info@tulkarmgarden.ps")
                    .coverImageUrl("https://example.com/hotels/tulkarm1.jpg")
                    .managerId(3L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Qalqilya Frontier Hotel")
                    .description("A welcoming hotel serving the agricultural heartland of Palestine.")
                    .historicalBackground("A gateway city with deep agricultural roots and a famous zoo.")
                    .address("1 Main Road, Qalqilya")
                    .city("Qalqilya")
                    .region("West Bank")
                    .starRating(2)
                    .phoneNumber("+970-9-2941234")
                    .email("frontier@qalqilyahotel.ps")
                    .coverImageUrl("https://example.com/hotels/qalqilya1.jpg")
                    .managerId(4L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotels.add(Hotel.builder()
                    .name("Salfit Eco Retreat")
                    .description("A sustainable eco-retreat nestled in the olive-tree-covered hills of Salfit.")
                    .historicalBackground("Salfit sits amid one of Palestine's oldest olive groves, some trees over 4000 years old.")
                    .address("Olive Grove Road, Salfit")
                    .city("Salfit")
                    .region("West Bank")
                    .starRating(3)
                    .phoneNumber("+970-9-2511234")
                    .email("stay@salfitecoreteat.ps")
                    .coverImageUrl("https://example.com/hotels/salfit1.jpg")
                    .managerId(5L)
                    .status(HotelStatus.ACTIVE)
                    .build());

            hotelRepository.saveAll(hotels);
            log.info("Loaded {} hotels", hotels.size());
        };
    }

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

                Review r2 = new Review();
                r2.setReviewerUserId(101L);
                r2.setTargetType(ReviewTargetType.EVENT);
                r2.setTargetId(firstEventId);
                r2.setRating(4);
                r2.setComment("Nice event, but it started a bit late.");
                r2.setStatus(ReviewStatus.PUBLISHED);

                reviewRepository.saveAll(List.of(r2));
                log.info("Loaded 1 review");

            } else {
                log.info("Reviews already exist, skipping review seed");
            }

            // ── Bookings ──────────────────────────────────────────────────────

            // ── Bookings ──────────────────────────────────────────────────────
            // TODO: booking seed will be added once Room seeding is in place
            // Bookings now require a proper Room entity reference (not a plain Long)
            log.info("Skipping booking seed — requires Room seed to be implemented first");
        };
    }

    @Bean
    CommandLineRunner initTableReservations(
            TableReservationRepository tableReservationRepository,
            HotelRepository hotelRepository) {
        return args -> {

            if (tableReservationRepository.count() > 0) {
                log.info("Database already initialized (table reservations exist), skipping load");
                return;
            }

            // fetch saved hotels by name so we have real managed entities with IDs
            Hotel grandPalace = hotelRepository.findAll().stream()
                    .filter(h -> h.getName().equals("Grand Palace Nablus"))
                    .findFirst().orElse(null);

            Hotel ramallahCity = hotelRepository.findAll().stream()
                    .filter(h -> h.getName().equals("Ramallah City Hotel"))
                    .findFirst().orElse(null);

            Hotel bethlehemStar = hotelRepository.findAll().stream()
                    .filter(h -> h.getName().equals("Bethlehem Star Inn"))
                    .findFirst().orElse(null);

            if (grandPalace == null || ramallahCity == null || bethlehemStar == null) {
                log.warn("Hotels not found — skipping table reservations seed");
                return;
            }

            List<TableReservation> reservations = new ArrayList<>();

            // TR1 — CONFIRMED, birthday dinner, premium table at Grand Palace Nablus
            TableReservation tr1 = new TableReservation();
            tr1.setReservationCode("TR-A1B2C3D4");
            tr1.setGuestCount(4);
            tr1.setReservationDateTime(LocalDateTime.now().plusDays(2).withHour(19).withMinute(0).withSecond(0).withNano(0));
            tr1.setDurationMinutes(120);
            tr1.setSpecialOccasion(SpecialOccasion.BIRTHDAY);
            tr1.setTableNumber("T5");
            tr1.setTableType(TableType.PREMIUM);
            tr1.setPreOrderItems("Birthday cake, champagne");
            tr1.setDietaryRestrictions("One guest is vegetarian");
            tr1.setStatus(TableReservationStatus.CONFIRMED);
            tr1.setHotel(grandPalace);
            reservations.add(tr1);

            // TR2 — PENDING, business lunch, standard table at Ramallah City Hotel
            TableReservation tr2 = new TableReservation();
            tr2.setReservationCode("TR-E5F6G7H8");
            tr2.setGuestCount(2);
            tr2.setReservationDateTime(LocalDateTime.now().plusDays(1).withHour(13).withMinute(0).withSecond(0).withNano(0));
            tr2.setDurationMinutes(90);
            tr2.setSpecialOccasion(SpecialOccasion.BUSINESS);
            tr2.setTableNumber("T2");
            tr2.setTableType(TableType.STANDARD);
            tr2.setStatus(TableReservationStatus.PENDING);
            tr2.setHotel(ramallahCity);
            reservations.add(tr2);

            // TR3 — CONFIRMED, anniversary dinner, outdoor table at Bethlehem Star Inn
            TableReservation tr3 = new TableReservation();
            tr3.setReservationCode("TR-I9J0K1L2");
            tr3.setGuestCount(2);
            tr3.setReservationDateTime(LocalDateTime.now().plusDays(5).withHour(20).withMinute(30).withSecond(0).withNano(0));
            tr3.setDurationMinutes(150);
            tr3.setSpecialOccasion(SpecialOccasion.ANNIVERSARY);
            tr3.setTableNumber("T8");
            tr3.setTableType(TableType.OUTDOOR);
            tr3.setPreOrderItems("Rose bouquet, wine");
            tr3.setStatus(TableReservationStatus.CONFIRMED);
            tr3.setHotel(bethlehemStar);
            reservations.add(tr3);

            // TR4 — CANCELLED, family lunch at Grand Palace Nablus
            TableReservation tr4 = new TableReservation();
            tr4.setReservationCode("TR-M3N4O5P6");
            tr4.setGuestCount(6);
            tr4.setReservationDateTime(LocalDateTime.now().plusDays(3).withHour(14).withMinute(0).withSecond(0).withNano(0));
            tr4.setDurationMinutes(120);
            tr4.setSpecialOccasion(SpecialOccasion.FAMILY);
            tr4.setTableNumber("T10");
            tr4.setTableType(TableType.STANDARD);
            tr4.setDietaryRestrictions("Two guests are gluten-free");
            tr4.setStatus(TableReservationStatus.CANCELLED);
            tr4.setCancelledAt(LocalDateTime.now().minusHours(5));
            tr4.setHotel(grandPalace);
            reservations.add(tr4);

            // TR5 — PENDING, no special occasion, standard table at Ramallah City Hotel
            TableReservation tr5 = new TableReservation();
            tr5.setReservationCode("TR-Q7R8S9T0");
            tr5.setGuestCount(3);
            tr5.setReservationDateTime(LocalDateTime.now().plusDays(4).withHour(12).withMinute(30).withSecond(0).withNano(0));
            tr5.setDurationMinutes(60);
            tr5.setTableNumber("T3");
            tr5.setTableType(TableType.STANDARD);
            tr5.setStatus(TableReservationStatus.PENDING);
            tr5.setHotel(ramallahCity);
            reservations.add(tr5);

            tableReservationRepository.saveAll(reservations);
            log.info("Loaded {} table reservations", reservations.size());
        };
    }

    @Bean
    CommandLineRunner initEventReservations(
            EventReservationRepository eventReservationRepository,
            EventRepository eventRepository) {
        return args -> {

            if (eventReservationRepository.count() > 0) {
                log.info("Database already initialized (event reservations exist), skipping load");
                return;
            }

            // fetch saved events by title so we have real managed entities with IDs
            Event culturalNight = eventRepository.findAll().stream()
                    .filter(e -> e.getTitle().equals("Cultural Night"))
                    .findFirst().orElse(null);

            Event kidsWorkshop = eventRepository.findAll().stream()
                    .filter(e -> e.getTitle().equals("Kids Workshop"))
                    .findFirst().orElse(null);

            if (culturalNight == null || kidsWorkshop == null) {
                log.warn("Events not found — skipping event reservations seed");
                return;
            }

            List<EventReservation> reservations = new ArrayList<>();

            // ER1 — CONFIRMED, Cultural Night, 2 adults
            EventReservation er1 = new EventReservation();
            er1.setReservationCode("ER-A1B2C3D4");
            er1.setEvent(culturalNight);
            er1.setParticipantsCount(2);
            er1.setTotalAmount(new BigDecimal("30.00"));
            er1.setCurrency("USD");
            er1.setDiscountPercentage(BigDecimal.ZERO);
            er1.setAgeRestriction(AgeRestriction.ALL_AGES);
            er1.setMeetingPoint("Hotel Lobby, Bethlehem");
            er1.setSpecialRequests("Window seats preferred");
            er1.setStatus(EventReservationStatus.CONFIRMED);
            reservations.add(er1);

            // ER2 — PENDING, Cultural Night, 4 adults, discount applied
            EventReservation er2 = new EventReservation();
            er2.setReservationCode("ER-E5F6G7H8");
            er2.setEvent(culturalNight);
            er2.setParticipantsCount(4);
            er2.setTotalAmount(new BigDecimal("60.00"));
            er2.setCurrency("USD");
            er2.setDiscountPercentage(new BigDecimal("10.00"));
            er2.setAgeRestriction(AgeRestriction.ALL_AGES);
            er2.setMeetingPoint("Hotel Lobby, Bethlehem");
            er2.setStatus(EventReservationStatus.PENDING);
            reservations.add(er2);

            // ER3 — CONFIRMED, Kids Workshop, 3 kids
            EventReservation er3 = new EventReservation();
            er3.setReservationCode("ER-I9J0K1L2");
            er3.setEvent(kidsWorkshop);
            er3.setParticipantsCount(3);
            er3.setTotalAmount(new BigDecimal("0.00"));
            er3.setCurrency("USD");
            er3.setDiscountPercentage(BigDecimal.ZERO);
            er3.setAgeRestriction(AgeRestriction.KIDS_ONLY);
            er3.setMeetingPoint("Main Street, Ramallah");
            er3.setSpecialRequests("Two of the kids are siblings");
            er3.setStatus(EventReservationStatus.CONFIRMED);
            reservations.add(er3);

            // ER4 — CANCELLED, Cultural Night, 1 adult
            EventReservation er4 = new EventReservation();
            er4.setReservationCode("ER-M3N4O5P6");
            er4.setEvent(culturalNight);
            er4.setParticipantsCount(1);
            er4.setTotalAmount(new BigDecimal("15.00"));
            er4.setCurrency("USD");
            er4.setDiscountPercentage(BigDecimal.ZERO);
            er4.setAgeRestriction(AgeRestriction.ALL_AGES);
            er4.setCancellationReason("Change of plans");
            er4.setCancelledAt(LocalDateTime.now().minusHours(3));
            er4.setStatus(EventReservationStatus.CANCELLED);
            reservations.add(er4);

            // ER5 — ATTENDED, Kids Workshop, 2 kids, with difficulty level
            EventReservation er5 = new EventReservation();
            er5.setReservationCode("ER-Q7R8S9T0");
            er5.setEvent(kidsWorkshop);
            er5.setParticipantsCount(2);
            er5.setTotalAmount(new BigDecimal("0.00"));
            er5.setCurrency("USD");
            er5.setDiscountPercentage(BigDecimal.ZERO);
            er5.setDifficultyLevel(DifficultyLevel.EASY);
            er5.setAgeRestriction(AgeRestriction.KIDS_ONLY);
            er5.setMinAge(5);
            er5.setMeetingPoint("Main Street, Ramallah");
            er5.setCheckedInAt(LocalDateTime.now().minusHours(1));
            er5.setStatus(EventReservationStatus.ATTENDED);
            reservations.add(er5);

            eventReservationRepository.saveAll(reservations);
            log.info("Loaded {} event reservations", reservations.size());
        };
    }

    @Bean
    CommandLineRunner initPayments(
            PaymentRepository paymentRepository,
            RefundRepository refundRepository,
            BookingRepository bookingRepository) {
        return args -> {

            if (paymentRepository.count() > 0) {
                log.info("Database already initialized (payments exist), skipping load");
                return;
            }

            // payments require bookings — skip if no bookings exist yet
            List<Booking> bookings = bookingRepository.findAll();
            if (bookings.isEmpty()) {
                log.warn("No bookings found — skipping payment and refund seed");
                return;
            }

            // seed payments for first 2 bookings
            Booking booking1 = bookings.get(0);
            Booking booking2 = bookings.size() > 1 ? bookings.get(1) : booking1;

            List<Payment> payments = new ArrayList<>();

            // P1 — SUCCEEDED payment for booking1 — credit card
            Payment p1 = new Payment();
            p1.setPaymentCode("PAY-2026-000001");
            p1.setUserId(booking1.getUserId());
            p1.setBooking(booking1);
            p1.setAmount(BigDecimal.valueOf(booking1.getTotalPrice()));
            p1.setCurrency("USD");
            p1.setPaymentMethod(PaymentMethod.CREDIT_CARD);
            p1.setPaymentStatus(PaymentStatus.SUCCEEDED);
            p1.setPaymentIntentId("PI_000000000001");
            p1.setTransactionId("TXN-00000001");
            p1.setFraudDetectionFlag(false);
            p1.setProcessedAt(LocalDateTime.now().minusDays(2));
            payments.add(p1);

            // P2 — FAILED payment for booking2 — debit card
            Payment p2 = new Payment();
            p2.setPaymentCode("PAY-2026-000002");
            p2.setUserId(booking2.getUserId());
            p2.setBooking(booking2);
            p2.setAmount(BigDecimal.valueOf(booking2.getTotalPrice()));
            p2.setCurrency("USD");
            p2.setPaymentMethod(PaymentMethod.DEBIT_CARD);
            p2.setPaymentStatus(PaymentStatus.FAILED);
            p2.setPaymentIntentId("PI_000000000002");
            p2.setFraudDetectionFlag(false);
            p2.setFailedAt(LocalDateTime.now().minusDays(1));
            p2.setFailureReason("Card declined by issuer");
            payments.add(p2);

            // P3 — SUCCEEDED split payment for booking2
            Payment p3 = new Payment();
            p3.setPaymentCode("PAY-2026-000003");
            p3.setUserId(booking2.getUserId());
            p3.setBooking(booking2);
            p3.setAmount(BigDecimal.valueOf(booking2.getTotalPrice()));
            p3.setCurrency("USD");
            p3.setPaymentMethod(PaymentMethod.SPLIT);
            p3.setSplitBetweenUsers("[{\"userId\": 1, \"amount\": " +
                    booking2.getTotalPrice() / 2 + "}, {\"userId\": 2, \"amount\": " +
                    booking2.getTotalPrice() / 2 + "}]");
            p3.setPaymentStatus(PaymentStatus.SUCCEEDED);
            p3.setPaymentIntentId("PI_000000000003");
            p3.setTransactionId("TXN-00000003");
            p3.setFraudDetectionFlag(false);
            p3.setProcessedAt(LocalDateTime.now().minusHours(12));
            payments.add(p3);

            List<Payment> savedPayments = paymentRepository.saveAll(payments);
            log.info("Loaded {} payments", savedPayments.size());

            // ── Refunds ───────────────────────────────────────────────────────
            // seed a refund for p1 if booking1 is CANCELLED and has a policy
            if (booking1.getStatus() == BookingStatus.CANCELLED
                    && booking1.getCancellationRefundPercentage() != null
                    && booking1.getCancellationRefundPercentage().compareTo(BigDecimal.ZERO) > 0) {

                Refund refund1 = new Refund();
                refund1.setPaymentId(savedPayments.get(0).getId());
                refund1.setRefundCode("REF-2026-000001");
                refund1.setAmount(booking1.getRefundAmount() != null
                        ? booking1.getRefundAmount()
                        : BigDecimal.valueOf(booking1.getTotalPrice())
                        .multiply(booking1.getCancellationRefundPercentage())
                        .divide(BigDecimal.valueOf(100), 2, java.math.RoundingMode.HALF_UP));
                refund1.setCurrency("USD");
                refund1.setRefundPercentage(booking1.getCancellationRefundPercentage());
                refund1.setReason("Guest cancelled within the allowed window");
                refund1.setStatus(RefundStatus.COMPLETED);
                refund1.setProcessedAt(LocalDateTime.now().minusDays(1));

                refundRepository.save(refund1);
                log.info("Loaded 1 refund");
            } else {
                log.info("Booking1 not eligible for refund seed — skipping refund seed");
            }
        };
    }

}