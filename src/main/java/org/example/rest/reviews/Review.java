package org.example.rest.reviews;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.rest.events.Event;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"event", "photos"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Review {

    // ── Identity ──────────────────────────────────────────────────────────────

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    // ── Relations ─────────────────────────────────────────────────────────────

    @NotNull(message = "Reviewer user ID is required")
    @Column(name = "reviewer_user_id", nullable = false)
    private Long reviewerUserId;                    // TODO: replace with @ManyToOne User when User entity exists

    // target_type + target_id kept generic so the same Review entity works
    // for both EVENT and HOTEL reviews (see ReviewTargetType enum).

    @NotNull(message = "Target type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 20)
    private ReviewTargetType targetType;            // EVENT or HOTEL

    @NotNull(message = "Target ID is required")
    @Column(name = "target_id", nullable = false)
    private Long targetId;                          // eventId or hotelId

    // Read-only convenience relation to Event.
    // insertable/updatable = false because target_id is the real FK column.
    // null when targetType = HOTEL.
    @ManyToOne(fetch = FetchType.LAZY)  // LAZY — loads Event data only when you actually access it
    @JoinColumn(name = "target_id", insertable = false, updatable = false)
    private Event event;

    // ── Core fields ───────────────────────────────────────────────────────────

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be between 1 and 5")
    @Max(value = 5, message = "Rating must be between 1 and 5")
    @Column(nullable = false)
    private Integer rating;

    @Size(max = 2000, message = "Comment must not exceed 2000 characters")
    @Column(columnDefinition = "TEXT")
    private String comment;

    @ElementCollection
    @CollectionTable(name = "review_photos", joinColumns = @JoinColumn(name = "review_id"))
    @Column(name = "photo_url", length = 2048)
    private List<String> photos = new ArrayList<>();

    // ── Status ────────────────────────────────────────────────────────────────

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewStatus status = ReviewStatus.PUBLISHED;

    // ── Optional fields ───────────────────────────────────────────────────────

    private LocalDateTime visitDate;

    @Size(max = 2000)
    @Column(columnDefinition = "TEXT")
    private String replyFromManager;

    private LocalDateTime replyAt;

    // ── Audit ─────────────────────────────────────────────────────────────────

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

}