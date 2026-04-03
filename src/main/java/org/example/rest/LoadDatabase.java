package org.example.rest;

import org.example.rest.amenity.Amenity;
import org.example.rest.amenity.AmenityCategory;
import org.example.rest.amenity.AmenityRepository;
import org.example.rest.booking.Booking;
import org.example.rest.booking.BookingRepository;
import org.example.rest.booking.BookingStatus;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.event.*;
import org.example.rest.eventreservation.*;
import org.example.rest.hotel.Hotel;
import org.example.rest.hotel.HotelRepository;
import org.example.rest.hotel.HotelStatus;
import org.example.rest.review.*;
import org.example.rest.security.user.AppUser;
import org.example.rest.security.user.UserRepository;
import org.example.rest.tablereservation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
class LoadDatabase {

    private static final Logger log = LoggerFactory.getLogger(LoadDatabase.class);

    @Bean
    @Order(2)
    CommandLineRunner initHotels(HotelRepository hotelRepository, AmenityRepository amenityRepository) {
        return args -> {
            // Amenities should be loaded first via initAmenities bean

            if (hotelRepository.count() > 0) {
                log.info("Database already initialized (hotels exist), skipping hotels load");
                return;
            }

            // Pre-load common amenities for hotels using findByName for filtering
            Amenity wifi = amenityRepository.findByName("WiFi").orElse(null);
            Amenity parking = amenityRepository.findByName("Parking").orElse(null);
            Amenity pool = amenityRepository.findByName("Swimming Pool").orElse(null);
            Amenity gym = amenityRepository.findByName("Fitness Center").orElse(null);
            Amenity restaurant = amenityRepository.findByName("Restaurant").orElse(null);
            Amenity spa = amenityRepository.findByName("Spa").orElse(null);
            Amenity concierge = amenityRepository.findByName("Concierge").orElse(null);
            Amenity business = amenityRepository.findByName("Business Center").orElse(null);

            List<Hotel> hotels = new ArrayList<>();

            Hotel grandPalace = Hotel.builder()
                    .name("Grand Palace Nablus")
                    .description("A luxury hotel in the heart of Nablus with stunning mountain views.")
                    .historicalBackground("Built on the site of an ancient caravanserai dating back to the Ottoman era.")
                    .address("1 Al-Najah Street, Nablus")
                    .city("Nablus").region("West Bank").starRating(5)
                    .phoneNumber("+970-9-2341234").email("info@grandpalacenablus.ps")
                    .websiteUrl("https://grandpalacenablus.ps")
                    .coverImageUrl("https://example.com/hotels/nablus1.jpg")
                    .managerId(3L).status(HotelStatus.ACTIVE).build();
            hotels.add(grandPalace);


            Hotel ramallah = Hotel.builder()
                    .name("Ramallah City Hotel")
                    .description("A modern hotel in central Ramallah, perfect for business and leisure travelers.")
                    .historicalBackground("Located in the modern downtown district, close to cultural landmarks.")
                    .address("15 Al-Manara Square, Ramallah")
                    .city("Ramallah").region("West Bank").starRating(4)
                    .phoneNumber("+970-2-2981234").email("stay@ramallahcityhotel.ps")
                    .coverImageUrl("https://example.com/hotels/ramallah1.jpg")
                    .managerId(2L).status(HotelStatus.ACTIVE).build();
            hotels.add(ramallah);

            Hotel bethlehem = Hotel.builder()
                    .name("Bethlehem Star Inn")
                    .description("A charming boutique hotel steps away from the Church of the Nativity.")
                    .historicalBackground("The building dates back to the early 1900s, originally a merchant's house.")
                    .address("Manger Square, Bethlehem")
                    .city("Bethlehem").region("West Bank").starRating(3)
                    .phoneNumber("+970-2-2741234").email("info@bethlehemstarinn.ps")
                    .coverImageUrl("https://example.com/hotels/bethlehem1.jpg")
                    .managerId(3L).status(HotelStatus.ACTIVE).build();
            hotels.add(bethlehem);

            Hotel jerusalem = Hotel.builder()
                    .name("Jerusalem Heritage Hotel")
                    .description("Experience the magic of Jerusalem with a stay in our heritage property.")
                    .historicalBackground("A restored 19th-century Ottoman-era building in the heart of the Old City.")
                    .address("12 Christian Quarter Road, Jerusalem")
                    .city("Jerusalem").region("West Bank").starRating(4)
                    .phoneNumber("+970-2-6271234").email("heritage@jerusalemhotel.ps")
                    .coverImageUrl("https://example.com/hotels/jerusalem1.jpg")
                    .managerId(2L).status(HotelStatus.ACTIVE).build();
            hotels.add(jerusalem);

            Hotel hebron = Hotel.builder()
                    .name("Hebron Hills Resort")
                    .description("Escape to the tranquil hills of Hebron — ideal for nature lovers.")
                    .historicalBackground("Surrounded by centuries-old olive groves with breathtaking valley views.")
                    .address("Old City Road, Hebron")
                    .city("Hebron").region("West Bank").starRating(3)
                    .phoneNumber("+970-2-2221234").email("info@hebronhillsresort.ps")
                    .coverImageUrl("https://example.com/hotels/hebron1.jpg")
                    .managerId(3L).status(HotelStatus.ACTIVE).build();
            hotels.add(hebron);

            Hotel jericho = Hotel.builder()
                    .name("Jericho Oasis Hotel")
                    .description("A serene retreat in the world's oldest city, featuring lush gardens and a large pool.")
                    .historicalBackground("Jericho has been continuously inhabited for over 10,000 years.")
                    .address("Ein Al-Sultan Road, Jericho")
                    .city("Jericho").region("West Bank").starRating(4)
                    .phoneNumber("+970-2-2321234").email("oasis@jerichohotel.ps")
                    .coverImageUrl("https://example.com/hotels/jericho1.jpg")
                    .managerId(2L).status(HotelStatus.ACTIVE).build();
            hotels.add(jericho);

            Hotel jenin = Hotel.builder()
                    .name("Jenin Cultural Lodge")
                    .description("A cozy lodge celebrating Jenin's rich cultural and artistic heritage.")
                    .historicalBackground("Jenin is known for its famous Freedom Theatre and vibrant arts scene.")
                    .address("22 Freedom Theatre Street, Jenin")
                    .city("Jenin").region("West Bank").starRating(2)
                    .phoneNumber("+970-4-2501234").email("lodge@jenincultural.ps")
                    .coverImageUrl("https://example.com/hotels/jenin1.jpg")
                    .managerId(3L).status(HotelStatus.ACTIVE).build();
            hotels.add(jenin);

            Hotel tulkarm = Hotel.builder()
                    .name("Tulkarm Garden Hotel")
                    .description("A comfortable mid-range hotel surrounded by citrus groves.")
                    .historicalBackground("Tulkarm is historically known as the Bride of the West Bank for its greenery.")
                    .address("5 Garden Street, Tulkarm")
                    .city("Tulkarm").region("West Bank").starRating(3)
                    .phoneNumber("+970-9-2671234").email("info@tulkarmgarden.ps")
                    .coverImageUrl("https://example.com/hotels/tulkarm1.jpg")
                    .managerId(3L).status(HotelStatus.ACTIVE).build();
            hotels.add(tulkarm);

            Hotel qalqilya = Hotel.builder()
                    .name("Qalqilya Frontier Hotel")
                    .description("A welcoming hotel serving the agricultural heartland of Palestine.")
                    .historicalBackground("A gateway city with deep agricultural roots and a famous zoo.")
                    .address("1 Main Road, Qalqilya")
                    .city("Qalqilya").region("West Bank").starRating(2)
                    .phoneNumber("+970-9-2941234").email("frontier@qalqilyahotel.ps")
                    .coverImageUrl("https://example.com/hotels/qalqilya1.jpg")
                    .managerId(2L).status(HotelStatus.ACTIVE).build();
            hotels.add(qalqilya);

            Hotel salfit = Hotel.builder()
                    .name("Salfit Eco Retreat")
                    .description("A sustainable eco-retreat nestled in the olive-tree-covered hills of Salfit.")
                    .historicalBackground("Salfit sits amid one of Palestine's oldest olive groves, some trees over 4000 years old.")
                    .address("Olive Grove Road, Salfit")
                    .city("Salfit").region("West Bank").starRating(3)
                    .phoneNumber("+970-9-2511234").email("stay@salfitecoreteat.ps")
                    .coverImageUrl("https://example.com/hotels/salfit1.jpg")
                    .managerId(2L).status(HotelStatus.ACTIVE).build();
            hotels.add(salfit);

            // Step 1: save hotels without amenities first
            hotelRepository.saveAll(hotels);

            // Step 2: link amenities after hotels are persisted — avoids
            // "detached entity passed to persist" since amenities were loaded
            // in a different CommandLineRunner session. Then save again to
            // write the hotel_amenities join table rows.
            if (wifi != null) grandPalace.getAmenities().add(wifi);
            if (parking != null) grandPalace.getAmenities().add(parking);
            if (pool != null) grandPalace.getAmenities().add(pool);
            if (gym != null) grandPalace.getAmenities().add(gym);
            if (restaurant != null) grandPalace.getAmenities().add(restaurant);
            if (spa != null) grandPalace.getAmenities().add(spa);
            if (concierge != null) grandPalace.getAmenities().add(concierge);
            if (business != null) grandPalace.getAmenities().add(business);

            if (wifi != null) ramallah.getAmenities().add(wifi);
            if (parking != null) ramallah.getAmenities().add(parking);
            if (gym != null) ramallah.getAmenities().add(gym);
            if (business != null) ramallah.getAmenities().add(business);
            if (concierge != null) ramallah.getAmenities().add(concierge);

            if (wifi != null) bethlehem.getAmenities().add(wifi);
            if (restaurant != null) bethlehem.getAmenities().add(restaurant);
            if (concierge != null) bethlehem.getAmenities().add(concierge);

            if (wifi != null) jerusalem.getAmenities().add(wifi);
            if (concierge != null) jerusalem.getAmenities().add(concierge);
            if (restaurant != null) jerusalem.getAmenities().add(restaurant);
            if (business != null) jerusalem.getAmenities().add(business);

            if (wifi != null) hebron.getAmenities().add(wifi);
            if (pool != null) hebron.getAmenities().add(pool);
            if (parking != null) hebron.getAmenities().add(parking);

            if (wifi != null) jericho.getAmenities().add(wifi);
            if (pool != null) jericho.getAmenities().add(pool);
            if (restaurant != null) jericho.getAmenities().add(restaurant);
            if (spa != null) jericho.getAmenities().add(spa);

            if (wifi != null) jenin.getAmenities().add(wifi);
            if (concierge != null) jenin.getAmenities().add(concierge);

            if (wifi != null) tulkarm.getAmenities().add(wifi);
            if (parking != null) tulkarm.getAmenities().add(parking);
            if (restaurant != null) tulkarm.getAmenities().add(restaurant);

            if (wifi != null) qalqilya.getAmenities().add(wifi);
            if (parking != null) qalqilya.getAmenities().add(parking);

            if (wifi != null) salfit.getAmenities().add(wifi);
            if (parking != null) salfit.getAmenities().add(parking);
            if (gym != null) salfit.getAmenities().add(gym);

            hotelRepository.saveAll(hotels);
            log.info("Loaded {} hotels", hotels.size());
        };
    }

    @Bean
    @Order(1)
    CommandLineRunner initAmenities(AmenityRepository amenityRepository) {
        return args -> {
            if (amenityRepository.count() > 0) {
                log.info("Database already initialized (amenities exist), skipping amenities load");
                return;
            }

            List<Amenity> amenities = new ArrayList<>();

            amenities.add(Amenity.builder()
                    .name("WiFi")
                    .description("High-speed wireless internet access throughout the hotel")
                    .iconCode("wifi")
                    .category(AmenityCategory.WIFI)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Parking")
                    .description("Free or paid parking available for guests")
                    .iconCode("parking")
                    .category(AmenityCategory.PARKING)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Swimming Pool")
                    .description("Outdoor or indoor swimming pool for guests")
                    .iconCode("pool")
                    .category(AmenityCategory.POOL)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Fitness Center")
                    .description("Fully equipped gym and fitness facilities")
                    .iconCode("gym")
                    .category(AmenityCategory.GYM)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Restaurant")
                    .description("On-site restaurant serving breakfast, lunch, and dinner")
                    .iconCode("restaurant")
                    .category(AmenityCategory.RESTAURANT)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Bar & Lounge")
                    .description("Full-service bar with cocktails and beverages")
                    .iconCode("bar")
                    .category(AmenityCategory.BAR)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Spa")
                    .description("Spa and wellness center with massage and beauty treatments")
                    .iconCode("spa")
                    .category(AmenityCategory.SPA)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Conference Room")
                    .description("Meeting and conference facilities for business events")
                    .iconCode("conference")
                    .category(AmenityCategory.CONFERENCE_ROOM)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Laundry Service")
                    .description("Laundry and dry cleaning services available")
                    .iconCode("laundry")
                    .category(AmenityCategory.LAUNDRY)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Room Service")
                    .description("24-hour room service for meals and beverages")
                    .iconCode("room-service")
                    .category(AmenityCategory.ROOM_SERVICE)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Concierge")
                    .description("Concierge service for reservations and recommendations")
                    .iconCode("concierge")
                    .category(AmenityCategory.CONCIERGE)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Business Center")
                    .description("Business center with computers, printers, and workstations")
                    .iconCode("business")
                    .category(AmenityCategory.BUSINESS_CENTER)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Pet Friendly")
                    .description("Pets are allowed in the hotel")
                    .iconCode("pets")
                    .category(AmenityCategory.PETS_ALLOWED)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Accessible Rooms")
                    .description("Wheelchair accessible rooms and facilities")
                    .iconCode("accessible")
                    .category(AmenityCategory.ACCESSIBLE)
                    .build());

            amenities.add(Amenity.builder()
                    .name("Other Amenities")
                    .description("Additional amenities available upon request")
                    .iconCode("other")
                    .category(AmenityCategory.OTHER)
                    .build());

            amenityRepository.saveAll(amenities);
            log.info("Loaded {} amenities", amenities.size());
        };
    }

    @Bean
    @Order(4)
    CommandLineRunner initDatabase(
            EventRepository eventRepository,
            ReviewRepository reviewRepository,
            BookingRepository bookingRepository,
            HotelRepository hotelRepository,
            UserRepository userRepository) {
        return args -> {

            // ── Events ────────────────────────────────────────────────────────

            if (eventRepository.count() == 0) {

                // Event requires a Hotel entity and an AppUser entity — look them up
                Hotel hotel1 = hotelRepository.findAll().stream()
                        .filter(h -> h.getName().equals("Grand Palace Nablus"))
                        .findFirst().orElse(null);

                Hotel hotel2 = hotelRepository.findAll().stream()
                        .filter(h -> h.getName().equals("Ramallah City Hotel"))
                        .findFirst().orElse(null);

                AppUser creator1 = userRepository.findById(1L).orElse(null);
                AppUser creator2 = userRepository.findById(2L).orElse(null);

                if (hotel1 == null || hotel2 == null || creator1 == null || creator2 == null) {
                    log.warn("Hotels or users not found — skipping event seed");
                } else {
                    Event e1 = new Event();
                    e1.setHotel(hotel1);
                    e1.setCreatedBy(creator1);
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
                    e2.setHotel(hotel2);
                    e2.setCreatedBy(creator2);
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
                }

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

                // Review requires an AppUser entity for reviewer — look up by ID
                AppUser reviewer = userRepository.findById(1L).orElse(null);

                if (reviewer == null) {
                    log.warn("Reviewer user not found — skipping review seed");
                    return;
                }

                Long firstEventId = existingEvents.get(0).getId();

                Review r2 = new Review();
                r2.setReviewer(reviewer);                        // was: setReviewerUserId(101L)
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
            log.info("Skipping booking seed — requires Room seed to be implemented first");
        };
    }

    @Bean
    @Order(5)
    CommandLineRunner initTableReservations(
            TableReservationRepository tableReservationRepository,
            HotelRepository hotelRepository) {
        return args -> {

            if (tableReservationRepository.count() > 0) {
                log.info("Database already initialized (table reservations exist), skipping load");
                return;
            }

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
    @Order(6)
    CommandLineRunner initEventReservations(
            EventReservationRepository eventReservationRepository,
            EventRepository eventRepository) {
        return args -> {

            if (eventReservationRepository.count() > 0) {
                log.info("Database already initialized (event reservations exist), skipping load");
                return;
            }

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
    @Order(3)
    CommandLineRunner initRoomsAndBookings(
            org.example.rest.room.RoomRepository roomRepository,
            org.example.rest.hotel.HotelRepository hotelRepository,
            org.example.rest.amenity.AmenityRepository amenityRepository,
            org.example.rest.cancellationpolicy.CancellationPolicyRepository cancellationPolicyRepository,
            BookingRepository bookingRepository,
            org.example.rest.pricingrule.PricingRuleRepository pricingRuleRepository,
            org.example.rest.inventory.InventoryRepository inventoryRepository) {
        return args -> {

            if (roomRepository.count() > 0) {
                log.info("Database already initialized (rooms exist), skipping rooms and bookings load");
                return;
            }

            Hotel grandPalace = hotelRepository.findAll().stream()
                    .filter(h -> h.getName().equals("Grand Palace Nablus"))
                    .findFirst().orElse(null);

            Hotel ramallahCity = hotelRepository.findAll().stream()
                    .filter(h -> h.getName().equals("Ramallah City Hotel"))
                    .findFirst().orElse(null);

            if (grandPalace == null || ramallahCity == null) {
                log.warn("Hotels not found — skipping rooms and bookings seed");
                return;
            }

            // ── Room amenities ────────────────────────────────────────────────

            java.util.function.BiFunction<String, org.example.rest.amenity.Amenity, org.example.rest.amenity.Amenity> findOrCreate =
                    (amenityName, newAmenity) -> amenityRepository.findByName(amenityName)
                            .orElseGet(() -> amenityRepository.save(newAmenity));

            org.example.rest.amenity.Amenity aWifi = findOrCreate.apply("WiFi",
                    org.example.rest.amenity.Amenity.builder()
                            .name("WiFi").description("High-speed wireless internet")
                            .iconCode("wifi").category(org.example.rest.amenity.AmenityCategory.WIFI).build());

            org.example.rest.amenity.Amenity aTv = findOrCreate.apply("Smart TV",
                    org.example.rest.amenity.Amenity.builder()
                            .name("Smart TV").description("55-inch smart TV with streaming apps")
                            .iconCode("tv").category(org.example.rest.amenity.AmenityCategory.OTHER).build());

            org.example.rest.amenity.Amenity aMinibar = findOrCreate.apply("Minibar",
                    org.example.rest.amenity.Amenity.builder()
                            .name("Minibar").description("Stocked minibar with beverages and snacks")
                            .iconCode("minibar").category(org.example.rest.amenity.AmenityCategory.ROOM_SERVICE).build());

            org.example.rest.amenity.Amenity aAc = findOrCreate.apply("Air Conditioning",
                    org.example.rest.amenity.Amenity.builder()
                            .name("Air Conditioning").description("Climate-controlled room")
                            .iconCode("ac").category(org.example.rest.amenity.AmenityCategory.OTHER).build());

            org.example.rest.amenity.Amenity aBalcony = findOrCreate.apply("Balcony",
                    org.example.rest.amenity.Amenity.builder()
                            .name("Balcony").description("Private balcony with mountain views")
                            .iconCode("balcony").category(org.example.rest.amenity.AmenityCategory.OTHER).build());

            org.example.rest.amenity.Amenity aBathtub = findOrCreate.apply("Bathtub",
                    org.example.rest.amenity.Amenity.builder()
                            .name("Bathtub").description("Luxury soaking bathtub")
                            .iconCode("bathtub").category(org.example.rest.amenity.AmenityCategory.OTHER).build());

            log.info("Room amenities ready (created or reused)");

            // ── Cancellation policies ─────────────────────────────────────────

            org.example.rest.cancellationpolicy.CancellationPolicy policyFlexible =
                    cancellationPolicyRepository.findByHotel_IdAndName(
                                    grandPalace.getId(), org.example.rest.cancellationpolicy.CancellationPolicyName.FLEXIBLE)
                            .orElseGet(() -> {
                                org.example.rest.cancellationpolicy.CancellationPolicy p =
                                        new org.example.rest.cancellationpolicy.CancellationPolicy();
                                p.setHotel(grandPalace);
                                p.setName(org.example.rest.cancellationpolicy.CancellationPolicyName.FLEXIBLE);
                                p.setDescription("Free cancellation if cancelled 7 or more days before check-in.");
                                p.setDaysBeforeCheckin(7);
                                p.setRefundPercentage(new BigDecimal("100.00"));
                                return cancellationPolicyRepository.save(p);
                            });

            org.example.rest.cancellationpolicy.CancellationPolicy policyStrict =
                    cancellationPolicyRepository.findByHotel_IdAndName(
                                    grandPalace.getId(), org.example.rest.cancellationpolicy.CancellationPolicyName.STRICT)
                            .orElseGet(() -> {
                                org.example.rest.cancellationpolicy.CancellationPolicy p =
                                        new org.example.rest.cancellationpolicy.CancellationPolicy();
                                p.setHotel(grandPalace);
                                p.setName(org.example.rest.cancellationpolicy.CancellationPolicyName.STRICT);
                                p.setDescription("No refund if cancelled fewer than 10 days before check-in.");
                                p.setDaysBeforeCheckin(10);
                                p.setRefundPercentage(new BigDecimal("0.00"));
                                return cancellationPolicyRepository.save(p);
                            });

            org.example.rest.cancellationpolicy.CancellationPolicy policyModerate =
                    cancellationPolicyRepository.findByHotel_IdAndName(
                                    ramallahCity.getId(), org.example.rest.cancellationpolicy.CancellationPolicyName.MODERATE)
                            .orElseGet(() -> {
                                org.example.rest.cancellationpolicy.CancellationPolicy p =
                                        new org.example.rest.cancellationpolicy.CancellationPolicy();
                                p.setHotel(ramallahCity);
                                p.setName(org.example.rest.cancellationpolicy.CancellationPolicyName.MODERATE);
                                p.setDescription("50% refund if cancelled 5 or more days before check-in.");
                                p.setDaysBeforeCheckin(5);
                                p.setRefundPercentage(new BigDecimal("50.00"));
                                return cancellationPolicyRepository.save(p);
                            });

            log.info("Cancellation policies ready (created or reused)");

            // ── Rooms ─────────────────────────────────────────────────────────

            org.example.rest.room.Room deluxeKing = org.example.rest.room.Room.builder()
                    .hotel(grandPalace).name("Deluxe King")
                    .roomType(org.example.rest.room.RoomType.DELUXE)
                    .description("Spacious king room with mountain views and luxury amenities.")
                    .maxCapacity(2).totalRooms(10).basePrice(new BigDecimal("150.00"))
                    .bedType("King").active(true).cancellationPolicyId(policyFlexible.getId())
                    .amenities(new java.util.HashSet<>(List.of(aWifi, aTv, aMinibar, aAc, aBalcony)))
                    .build();

            org.example.rest.room.Room standardTwin = org.example.rest.room.Room.builder()
                    .hotel(grandPalace).name("Standard Twin")
                    .roomType(org.example.rest.room.RoomType.TWIN)
                    .description("Comfortable twin room with garden views.")
                    .maxCapacity(2).totalRooms(15).basePrice(new BigDecimal("90.00"))
                    .bedType("Twin").active(true).cancellationPolicyId(policyStrict.getId())
                    .amenities(new java.util.HashSet<>(List.of(aWifi, aTv, aAc)))
                    .build();

            org.example.rest.room.Room suite = org.example.rest.room.Room.builder()
                    .hotel(ramallahCity).name("Executive Suite")
                    .roomType(org.example.rest.room.RoomType.SUITE)
                    .description("Luxury suite with separate living area, bathtub, and city views.")
                    .maxCapacity(3).totalRooms(5).basePrice(new BigDecimal("250.00"))
                    .bedType("King").active(true).cancellationPolicyId(policyModerate.getId())
                    .amenities(new java.util.HashSet<>(List.of(aWifi, aTv, aMinibar, aAc, aBathtub)))
                    .build();

            org.example.rest.room.Room standardDouble = org.example.rest.room.Room.builder()
                    .hotel(ramallahCity).name("Standard Double")
                    .roomType(org.example.rest.room.RoomType.DOUBLE)
                    .description("Modern double room in the heart of Ramallah.")
                    .maxCapacity(2).totalRooms(20).basePrice(new BigDecimal("80.00"))
                    .bedType("Double").active(true).cancellationPolicyId(policyModerate.getId())
                    .amenities(new java.util.HashSet<>(List.of(aWifi, aTv, aAc)))
                    .build();

            // ── Inactive rooms for testing ───────────────────────────────

            org.example.rest.room.Room inactiveRoom1 = org.example.rest.room.Room.builder()
                    .hotel(grandPalace)
                    .name("Inactive Deluxe")
                    .roomType(org.example.rest.room.RoomType.DELUXE)
                    .description("Inactive room for testing booking restrictions.")
                    .maxCapacity(2)
                    .totalRooms(5)
                    .basePrice(new BigDecimal("120.00"))
                    .bedType("Queen")
                    .active(false) // IMPORTANT
                    .cancellationPolicyId(policyFlexible.getId())
                    .amenities(new java.util.HashSet<>(List.of(aWifi, aTv, aAc)))
                    .build();

            org.example.rest.room.Room inactiveRoom2 = org.example.rest.room.Room.builder()
                    .hotel(ramallahCity)
                    .name("Inactive Standard")
                    .roomType(org.example.rest.room.RoomType.DOUBLE)
                    .description("Inactive standard room for testing.")
                    .maxCapacity(2)
                    .totalRooms(3)
                    .basePrice(new BigDecimal("80.00"))
                    .bedType("Twin")
                    .active(false) // IMPORTANT
                    .cancellationPolicyId(policyModerate.getId())
                    .amenities(new java.util.HashSet<>(List.of(aWifi, aAc)))
                    .build();

            List<org.example.rest.room.Room> savedRooms = roomRepository.saveAll(
                    List.of(deluxeKing, standardTwin, suite, standardDouble, inactiveRoom1, inactiveRoom2));
            log.info("Loaded {} rooms", savedRooms.size());

            org.example.rest.room.Room roomDeluxe = savedRooms.get(0);
            org.example.rest.room.Room roomTwin   = savedRooms.get(1);
            org.example.rest.room.Room roomSuite  = savedRooms.get(2);
            org.example.rest.room.Room roomDouble = savedRooms.get(3);

            // ── Pricing rules ─────────────────────────────────────────────────
            // One rule per room covering today + 400 days — enough for any test booking.
            // Priority 1 so it's always picked up by PricingRuleService.

            LocalDate today = LocalDate.now();
            LocalDate fourHundredDaysAhead = today.plusDays(400);

            List<org.example.rest.pricingrule.PricingRule> pricingRules = List.of(
                    org.example.rest.pricingrule.PricingRule.builder()
                            .room(roomDeluxe).name("Standard Rate")
                            .description("Standard nightly rate for Deluxe King")
                            .startDate(today).endDate(fourHundredDaysAhead)
                            .pricePerNight(new BigDecimal("150.00")).priority(1).active(true).build(),

                    org.example.rest.pricingrule.PricingRule.builder()
                            .room(roomTwin).name("Standard Rate")
                            .description("Standard nightly rate for Standard Twin")
                            .startDate(today).endDate(fourHundredDaysAhead)
                            .pricePerNight(new BigDecimal("90.00")).priority(1).active(true).build(),

                    org.example.rest.pricingrule.PricingRule.builder()
                            .room(roomSuite).name("Standard Rate")
                            .description("Standard nightly rate for Executive Suite")
                            .startDate(today).endDate(fourHundredDaysAhead)
                            .pricePerNight(new BigDecimal("250.00")).priority(1).active(true).build(),

                    org.example.rest.pricingrule.PricingRule.builder()
                            .room(roomDouble).name("Standard Rate")
                            .description("Standard nightly rate for Standard Double")
                            .startDate(today).endDate(fourHundredDaysAhead)
                            .pricePerNight(new BigDecimal("80.00")).priority(1).active(true).build()
            );
            pricingRuleRepository.saveAll(pricingRules);
            log.info("Loaded {} pricing rules", pricingRules.size());

            // ── Inventory ─────────────────────────────────────────────────────
            // One inventory record per room per day for the next 400 days.
            // availableRooms starts at totalRooms (fully available).

            List<org.example.rest.inventory.Inventory> inventories = new ArrayList<>();
            List<org.example.rest.room.Room> roomsToInventory = List.of(roomDeluxe, roomTwin, roomSuite, roomDouble);

            for (org.example.rest.room.Room room : roomsToInventory) {
                for (int i = 0; i < 400; i++) {
                    inventories.add(org.example.rest.inventory.Inventory.builder()
                            .room(room)
                            .date(today.plusDays(i))
                            .totalRooms(room.getTotalRooms())
                            .availableRooms(room.getTotalRooms())
                            .build());
                }
            }
            inventoryRepository.saveAll(inventories);
            log.info("Loaded {} inventory records ({} rooms x 400 days)", inventories.size(), roomsToInventory.size());

            // ── Bookings ──────────────────────────────────────────────────────
            // FIX: use real seeded user IDs (1=admin, 2=manager, 3=user).
            // Also reduce inventory for the booked nights to keep data consistent.

            if (bookingRepository.count() == 0) {

                // b1: user (id=3) books Deluxe King, check-in +14, check-out +17 (3 nights)
                Booking b1 = new Booking();
                b1.setUserId(5L);
                b1.setRoom(roomDeluxe);
                b1.setNumberOfGuests(2);
                b1.setTotalPrice(450.00); // 3 nights x 150
                b1.setCheckInDate(today.plusDays(14));
                b1.setCheckOutDate(today.plusDays(17));
                b1.setBookingDate(LocalDateTime.now().minusDays(2));
                b1.setStatus(BookingStatus.CONFIRMED);
                b1.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b1.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b1.setCancellationDaysBeforeCheckin(7);
                b1.setCancellationRefundPercentage(new BigDecimal("100.00"));

                // b2: user (id=3) books Executive Suite, check-in +30, check-out +32 (2 nights)
                Booking b2 = new Booking();
                b2.setUserId(5L);
                b2.setRoom(roomSuite);
                b2.setNumberOfGuests(2);
                b2.setTotalPrice(500.00); // 2 nights x 250
                b2.setCheckInDate(today.plusDays(30));
                b2.setCheckOutDate(today.plusDays(32));
                b2.setBookingDate(LocalDateTime.now().minusDays(1));
                b2.setStatus(BookingStatus.PENDING);
                b2.setCancellationPolicyName(CancellationPolicyName.MODERATE);
                b2.setCancellationPolicyDescription("50% refund if cancelled 5 or more days before check-in.");
                b2.setCancellationDaysBeforeCheckin(5);
                b2.setCancellationRefundPercentage(new BigDecimal("50.00"));

                // b3: manager (id=2) books Standard Twin — already CANCELLED, no inventory impact
                Booking b3 = new Booking();
                b3.setUserId(5L);
                b3.setRoom(roomTwin);
                b3.setNumberOfGuests(2);
                b3.setTotalPrice(270.00); // 3 nights x 90
                b3.setCheckInDate(today.plusDays(40));
                b3.setCheckOutDate(today.plusDays(43));
                b3.setBookingDate(LocalDateTime.now().minusDays(5));
                b3.setStatus(BookingStatus.CANCELLED);
                b3.setCancellationPolicyName(CancellationPolicyName.STRICT);
                b3.setCancellationPolicyDescription("No refund if cancelled fewer than 10 days before check-in.");
                b3.setCancellationDaysBeforeCheckin(10);
                b3.setCancellationRefundPercentage(new BigDecimal("0.00"));
                b3.setRefundAmount(new BigDecimal("0.00"));

                // b4: admin (id=1) books Standard Double, check-in +50, check-out +52 (2 nights)
                Booking b4 = new Booking();
                b4.setUserId(5L);
                b4.setRoom(roomDouble);
                b4.setNumberOfGuests(2);
                b4.setTotalPrice(160.00); // 2 nights x 80
                b4.setCheckInDate(today.plusDays(50));
                b4.setCheckOutDate(today.plusDays(52));
                b4.setBookingDate(LocalDateTime.now().minusHours(3));
                b4.setStatus(BookingStatus.CONFIRMED);
                b4.setCancellationPolicyName(CancellationPolicyName.MODERATE);
                b4.setCancellationPolicyDescription("50% refund if cancelled 5 or more days before check-in.");
                b4.setCancellationDaysBeforeCheckin(5);
                b4.setCancellationRefundPercentage(new BigDecimal("50.00"));

                Booking b5 = new Booking();
                b5.setUserId(4L);
                b5.setRoom(roomDouble);
                b5.setNumberOfGuests(2);
                b5.setTotalPrice(160.00); // 2 nights x 80
                b5.setCheckInDate(today.plusDays(50));
                b5.setCheckOutDate(today.plusDays(55));
                b5.setBookingDate(LocalDateTime.now().minusHours(6));
                b5.setStatus(BookingStatus.CONFIRMED);
                b5.setCancellationPolicyName(CancellationPolicyName.MODERATE);
                b5.setCancellationPolicyDescription("50% refund if cancelled 5 or more days before check-in.");
                b5.setCancellationDaysBeforeCheckin(5);
                b5.setCancellationRefundPercentage(new BigDecimal("50.00"));

                Booking b6 = new Booking();
                b6.setUserId(4L);
                b6.setRoom(roomDeluxe);
                b6.setNumberOfGuests(2);
                b6.setTotalPrice(450.00);
                b6.setCheckInDate(today.plusDays(14));
                b6.setCheckOutDate(today.plusDays(17));
                b6.setBookingDate(LocalDateTime.now().minusHours(11));
                b6.setStatus(BookingStatus.CONFIRMED);
                b6.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b6.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b6.setCancellationDaysBeforeCheckin(7);
                b6.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b7 = new Booking();
                b7.setUserId(5L);
                b7.setRoom(roomDeluxe);
                b7.setNumberOfGuests(2);
                b7.setTotalPrice(450.00);
                b7.setCheckInDate(today.plusDays(14));
                b7.setCheckOutDate(today.plusDays(17));
                b7.setBookingDate(LocalDateTime.now().minusHours(12));
                b7.setStatus(BookingStatus.CONFIRMED);
                b7.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b7.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b7.setCancellationDaysBeforeCheckin(7);
                b7.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b8 = new Booking();
                b8.setUserId(4L);
                b8.setRoom(roomDeluxe);
                b8.setNumberOfGuests(2);
                b8.setTotalPrice(450.00);
                b8.setCheckInDate(today.plusDays(14));
                b8.setCheckOutDate(today.plusDays(17));
                b8.setBookingDate(LocalDateTime.now().minusHours(13));
                b8.setStatus(BookingStatus.CONFIRMED);
                b8.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b8.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b8.setCancellationDaysBeforeCheckin(7);
                b8.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b9 = new Booking();
                b9.setUserId(5L);
                b9.setRoom(roomDeluxe);
                b9.setNumberOfGuests(2);
                b9.setTotalPrice(450.00);
                b9.setCheckInDate(today.plusDays(14));
                b9.setCheckOutDate(today.plusDays(17));
                b9.setBookingDate(LocalDateTime.now().minusHours(14));
                b9.setStatus(BookingStatus.CONFIRMED);
                b9.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b9.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b9.setCancellationDaysBeforeCheckin(7);
                b9.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b10 = new Booking();
                b10.setUserId(4L);
                b10.setRoom(roomDeluxe);
                b10.setNumberOfGuests(2);
                b10.setTotalPrice(450.00);
                b10.setCheckInDate(today.plusDays(14));
                b10.setCheckOutDate(today.plusDays(17));
                b10.setBookingDate(LocalDateTime.now().minusHours(15));
                b10.setStatus(BookingStatus.CONFIRMED);
                b10.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b10.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b10.setCancellationDaysBeforeCheckin(7);
                b10.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b11 = new Booking();
                b11.setUserId(5L);
                b11.setRoom(roomDeluxe);
                b11.setNumberOfGuests(2);
                b11.setTotalPrice(450.00);
                b11.setCheckInDate(today.plusDays(14));
                b11.setCheckOutDate(today.plusDays(17));
                b11.setBookingDate(LocalDateTime.now().minusHours(16));
                b11.setStatus(BookingStatus.CONFIRMED);
                b11.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b11.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b11.setCancellationDaysBeforeCheckin(7);
                b11.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b12 = new Booking();
                b12.setUserId(4L);
                b12.setRoom(roomDeluxe);
                b12.setNumberOfGuests(2);
                b12.setTotalPrice(450.00);
                b12.setCheckInDate(today.plusDays(14));
                b12.setCheckOutDate(today.plusDays(17));
                b12.setBookingDate(LocalDateTime.now().minusHours(17));
                b12.setStatus(BookingStatus.CONFIRMED);
                b12.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b12.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b12.setCancellationDaysBeforeCheckin(7);
                b12.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b13 = new Booking();
                b13.setUserId(5L);
                b13.setRoom(roomDeluxe);
                b13.setNumberOfGuests(2);
                b13.setTotalPrice(450.00);
                b13.setCheckInDate(today.plusDays(14));
                b13.setCheckOutDate(today.plusDays(17));
                b13.setBookingDate(LocalDateTime.now().minusHours(18));
                b13.setStatus(BookingStatus.CONFIRMED);
                b13.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b13.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b13.setCancellationDaysBeforeCheckin(7);
                b13.setCancellationRefundPercentage(new BigDecimal("100.00"));

                Booking b14 = new Booking();
                b14.setUserId(4L);
                b14.setRoom(roomDeluxe);
                b14.setNumberOfGuests(2);
                b14.setTotalPrice(450.00); // 3 nights x 150
                b14.setCheckInDate(today.plusDays(14));
                b14.setCheckOutDate(today.plusDays(17));
                b14.setBookingDate(LocalDateTime.now().minusHours(10));
                b14.setStatus(BookingStatus.CONFIRMED);
                b14.setCancellationPolicyName(CancellationPolicyName.FLEXIBLE);
                b14.setCancellationPolicyDescription("Free cancellation if cancelled 7 or more days before check-in.");
                b14.setCancellationDaysBeforeCheckin(7);
                b14.setCancellationRefundPercentage(new BigDecimal("100.00"));

                bookingRepository.saveAll(List.of(
                        b1, b2, b3, b4,
                        b5, b6, b7, b8, b9, b10, b11, b12, b13,b14
                ));
                log.info("Loaded 14 bookings");

                // Reduce inventory for active bookings (CONFIRMED/PENDING) to keep data consistent
                // b1: roomDeluxe nights +14, +15, +16
                for (int i = 14; i < 17; i++) {
                    inventoryRepository.findByRoomIdAndDate(roomDeluxe.getId(), today.plusDays(i))
                            .ifPresent(inv -> {
                                for (int j = 0; j < 10; j++) {
                                    inv.reserve(1);
                                }
                                inventoryRepository.save(inv);
                            });
                }
                // b2: roomSuite nights +30, +31
                for (int i = 30; i < 32; i++) {
                    inventoryRepository.findByRoomIdAndDate(roomSuite.getId(), today.plusDays(i))
                            .ifPresent(inv -> { inv.reserve(1); inventoryRepository.save(inv); });
                }
                // b3 is CANCELLED — no inventory deduction needed
                // b4: roomDouble nights +50, +51
                for (int i = 50; i < 52; i++) {
                    inventoryRepository.findByRoomIdAndDate(roomDouble.getId(), today.plusDays(i))
                            .ifPresent(inv -> { inv.reserve(1); inventoryRepository.save(inv); });
                }

                // b5: roomDouble nights +50, +51, +52, +53, +54 (5 nights)
                for (int i = 50; i < 55; i++) {
                    inventoryRepository.findByRoomIdAndDate(roomDouble.getId(), today.plusDays(i))
                            .ifPresent(inv -> { inv.reserve(1); inventoryRepository.save(inv); });
                }
                log.info("Inventory adjusted for active bookings");

            } else {
                log.info("Bookings already exist, skipping booking seed");
            }
        };
    }
}