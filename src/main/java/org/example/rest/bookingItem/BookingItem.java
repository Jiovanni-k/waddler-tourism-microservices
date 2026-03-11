package org.example.rest.bookingItem;

import jakarta.persistence.*;
import lombok.*;
import org.example.rest.roomType.RoomType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "booking_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Parent booking
  //  @ManyToOne(fetch = FetchType.LAZY, optional = false)
 //   @JoinColumn(name = "booking_id", nullable = false)
  //  private Booking booking;

    // Which room type was booked
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    @Column(nullable = false)
    private LocalDate checkIn;

    @Column(nullable = false)
    private LocalDate checkOut;

    // Number of rooms of this type booked in one item
    @Column(nullable = false)
    @Builder.Default
    private Integer roomCount = 1;

    // Price per night SNAPSHOTTED at booking time
    // Never recalculated from PricingRule after booking is confirmed
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    // Total = pricePerNight × nights × roomCount — stored for fast reads
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    // ── helpers ───────────────────────────────────────────────────────────────

    public long getNights() {
        return checkIn.until(checkOut, java.time.temporal.ChronoUnit.DAYS);
    }

    public void calculateTotalPrice() {
        this.totalPrice = pricePerNight
                .multiply(BigDecimal.valueOf(getNights()))
                .multiply(BigDecimal.valueOf(roomCount));
    }
}