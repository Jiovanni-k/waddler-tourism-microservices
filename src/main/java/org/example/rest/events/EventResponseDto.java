package org.example.rest.events;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class EventResponseDto {

    // ── Identity & relations ──────────────────────────────────────────────────

    private Long id;
    private Long hotelId;
    private Long createdBy;

    // ── Core ──────────────────────────────────────────────────────────────────

    private String title;
    private String description;
    private EventCategory category;
    private List<String> tags;

    // ── Time & place ──────────────────────────────────────────────────────────

    private LocalDateTime startDateTime;        // changed from OffsetDateTime
    private LocalDateTime endDateTime;          // changed from OffsetDateTime

    private EventLocationType locationType;
    private String address;
    private String city;

    // ── Capacity & pricing ────────────────────────────────────────────────────

    private Long    price;
    private String  currency;
    private Integer capacityTotal;
    private Integer maxPerUser;
    private Integer bookingCutoffMinutes;

    // ── Media ─────────────────────────────────────────────────────────────────

    private List<String> photos;
    private String bannerImageUrl;

    // ── Status & rules ────────────────────────────────────────────────────────

    private EventStatus status;

    private Boolean refundEnabled;
    private Integer refundPercent;
    private Boolean requiresApproval;

    // ── Ratings — derived from reviews table, populated in service layer ──────

    private Double avgRating;
    private Long   reviewsCount;

    // ── Audit ─────────────────────────────────────────────────────────────────

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}