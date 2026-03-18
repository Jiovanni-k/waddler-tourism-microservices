package org.example.rest.roomType;

import jakarta.persistence.*;
import lombok.*;
import org.example.rest.booking.Booking;
import org.example.rest.hotel.Hotel;
import org.example.rest.inventory.Inventory;
import org.example.rest.pricingRule.PricingRule;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "room_types",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_roomtype_hotel_name",
                columnNames = {"hotel_id", "name"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Owning hotel
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hotel_id", nullable = false)
    private Hotel hotel;

    @Column(nullable = false, length = 100)
    private String name;              // e.g. "Deluxe King", "Standard Twin"

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Integer maxCapacity;      // max number of guests

    @Column(nullable = false)
    private Integer totalRooms;       // physical rooms of this type in the hotel

    // Base price per night — used when no PricingRule applies
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    @Column(length = 50)
    private String bedType;           // e.g. "King", "Twin", "Double"

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;    // soft-disable a room type without deleting

    // Inventory entries (one per date)
    @OneToMany(mappedBy = "roomType", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Inventory> inventories = new ArrayList<>();

    // Pricing rules for this room type
    @OneToMany(mappedBy = "roomType", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PricingRule> pricingRules = new ArrayList<>();

    // All bookings made for this room type
    // FetchType.LAZY — never load all bookings unless explicitly needed
    // No cascade, no orphanRemoval — bookings have their own lifecycle
    @OneToMany(mappedBy = "roomType", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Booking> bookings = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── helpers ───────────────────────────────────────────────���───────────────

    public void addInventory(Inventory inventory) {
        inventories.add(inventory);
        inventory.setRoomType(this);
    }

    public void removeInventory(Inventory inventory) {
        inventories.remove(inventory);
        inventory.setRoomType(null);
    }

    public void addPricingRule(PricingRule rule) {
        pricingRules.add(rule);
        rule.setRoomType(this);
    }

    public void removePricingRule(PricingRule rule) {
        pricingRules.remove(rule);
        rule.setRoomType(null);
    }
}