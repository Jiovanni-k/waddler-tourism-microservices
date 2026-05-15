package org.example.rest;

import lombok.RequiredArgsConstructor;
import org.example.rest.cancellationpolicy.CancellationPolicy;
import org.example.rest.cancellationpolicy.CancellationPolicyName;
import org.example.rest.cancellationpolicy.CancellationPolicyRepository;
import org.example.rest.hotel.Hotel;
import org.example.rest.hotel.HotelRepository;
import org.example.rest.hotel.HotelStatus;
import org.example.rest.inventory.Inventory;
import org.example.rest.inventory.InventoryRepository;
import org.example.rest.room.Room;
import org.example.rest.room.RoomRepository;
import org.example.rest.room.RoomType;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class BookingServiceSeeder {
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryRepository inventoryRepository;
    private final CancellationPolicyRepository cancellationPolicyRepository;

    @Bean
    CommandLineRunner seedBookingData() {
        return args -> {
            if (hotelRepository.count() > 0) return;
            Hotel hotel = hotelRepository.save(Hotel.builder()
                    .name("Absolute Cinema Hotel")
                    .address("Microservice Demo Street")
                    .city("Ramallah")
                    .status(HotelStatus.ACTIVE)
                    .managerId(1L)
                    .build());

            CancellationPolicy policy = cancellationPolicyRepository.save(CancellationPolicy.builder()
                    .hotel(hotel)
                    .name(CancellationPolicyName.MODERATE)
                    .description("Cancel at least 3 days before check-in for a 75% refund.")
                    .daysBeforeCheckin(3)
                    .refundPercentage(new BigDecimal("75.00"))
                    .build());

            Room room = roomRepository.save(Room.builder()
                    .hotel(hotel)
                    .cancellationPolicyId(policy.getId())
                    .name("Cinema Suite")
                    .roomType(RoomType.SUITE)
                    .maxCapacity(4)
                    .totalRooms(5)
                    .basePrice(new BigDecimal("120.00"))
                    .active(true)
                    .build());

            LocalDate start = LocalDate.now();
            for (int i = 0; i < 90; i++) {
                inventoryRepository.save(Inventory.builder()
                        .room(room)
                        .date(start.plusDays(i))
                        .totalRooms(room.getTotalRooms())
                        .availableRooms(room.getTotalRooms())
                        .build());
            }
        };
    }
}