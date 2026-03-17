package org.example.rest.inventory;

import jakarta.persistence.*;
import lombok.*;
import org.example.rest.roomType.RoomType;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "inventory",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_inventory_roomtype_date",
                columnNames = {"room_type_id", "date"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    // One row per date — e.g. 2026-07-15
    @Column(nullable = false)
    private LocalDate date;

    // Total physical rooms of this type
    @Column(nullable = false)
    private Integer totalRooms;

    // Rooms not yet booked for this date
    // Decremented on booking, incremented on cancellation
    @Column(nullable = false)
    private Integer availableRooms;

    // Optimistic locking — prevents overbooking under concurrent requests
    @Version
    private Long version;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── helpers ───────────────────────────────────────────────────────────────

    public boolean hasAvailability(int requested) {
        return availableRooms >= requested;
    }

    public void reserve(int count) {
        if (!hasAvailability(count)) {
            throw new IllegalStateException(
                    "Not enough rooms available on " + date + " (requested=" + count
                            + ", available=" + availableRooms + ")"
            );
        }
        this.availableRooms -= count;
    }

    public void release(int count) {
        this.availableRooms = Math.min(availableRooms + count, totalRooms);
    }
}