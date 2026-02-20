package org.example.rest.reviews;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "reviews",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_review_user_target",
                columnNames = {"reviewer_user_id", "target_type", "target_id"}
        ),
        indexes = {
                @Index(name = "idx_review_target", columnList = "target_type,target_id"),
                @Index(name = "idx_review_status", columnList = "status"),
                @Index(name = "idx_review_reviewer", columnList = "reviewer_user_id")
        }
)
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="reviewer_user_id", nullable = false)
    private Long reviewerUserId;

    @Enumerated(EnumType.STRING)
    @Column(name="target_type", nullable = false, length = 20)
    private ReviewTargetType targetType;

    @Column(name="target_id", nullable = false)
    private Long targetId;

    @Column(nullable = false)
    private Integer rating; // 1..5

    @Column(columnDefinition = "TEXT")
    private String comment;

    // store as CSV or JSON string (simple approach)
    @Column(columnDefinition = "TEXT")
    private String photos; // e.g. "url1,url2" OR JSON string

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReviewStatus status;

    private Instant visitDate; // hotel checkout date or event date (optional)

    @Column(columnDefinition = "TEXT")
    private String replyFromManager;

    private Instant replyAt;

    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        if (status == null) status = ReviewStatus.PUBLISHED;
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    // getters/setters

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReviewerUserId() { return reviewerUserId; }
    public void setReviewerUserId(Long reviewerUserId) { this.reviewerUserId = reviewerUserId; }

    public ReviewTargetType getTargetType() { return targetType; }
    public void setTargetType(ReviewTargetType targetType) { this.targetType = targetType; }

    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getPhotos() { return photos; }
    public void setPhotos(String photos) { this.photos = photos; }

    public ReviewStatus getStatus() { return status; }
    public void setStatus(ReviewStatus status) { this.status = status; }

    public Instant getVisitDate() { return visitDate; }
    public void setVisitDate(Instant visitDate) { this.visitDate = visitDate; }

    public String getReplyFromManager() { return replyFromManager; }
    public void setReplyFromManager(String replyFromManager) { this.replyFromManager = replyFromManager; }

    public Instant getReplyAt() { return replyAt; }
    public void setReplyAt(Instant replyAt) { this.replyAt = replyAt; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}