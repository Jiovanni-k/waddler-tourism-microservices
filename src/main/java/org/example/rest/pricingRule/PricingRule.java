package org.example.rest.pricingRule;

import jakarta.persistence.*;
import lombok.*;
import org.example.rest.roomType.RoomType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "pricing_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PricingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    @Column(nullable = false, length = 100)
    private String name;               // e.g. "Eid Holiday Rate", "Weekend Surcharge"

    @Column(length = 255)
    private String description;

    // Date range this rule applies to
    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    // Override price per night when this rule is active
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    // Higher priority wins when multiple rules overlap the same date
    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── helpers ─────────────────────────────���─────────────────────────────────

    public boolean appliesTo(LocalDate date) {
        return active
                && !date.isBefore(startDate)
                && !date.isAfter(endDate);
    }
}