package org.example.rest.reviews;

import java.time.Instant;
import java.util.List;

public class ReviewResponseDto {

    private Long id;
    private Long reviewerUserId;
    private String reviewerName;
    private ReviewTargetType targetType;
    private Long targetId;

    private Integer rating;
    private String comment;
    private List<String> photos;

    private ReviewStatus status;

    private Instant visitDate;

    private String replyFromManager;
    private Instant replyAt;

    private Instant createdAt;
    private Instant updatedAt;

    private Boolean canEdit; // optional

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getReviewerUserId() { return reviewerUserId; }
    public void setReviewerUserId(Long reviewerUserId) { this.reviewerUserId = reviewerUserId; }

    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }

    public ReviewTargetType getTargetType() { return targetType; }
    public void setTargetType(ReviewTargetType targetType) { this.targetType = targetType; }

    public Long getTargetId() { return targetId; }
    public void setTargetId(Long targetId) { this.targetId = targetId; }

    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public List<String> getPhotos() { return photos; }
    public void setPhotos(List<String> photos) { this.photos = photos; }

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

    public Boolean getCanEdit() { return canEdit; }
    public void setCanEdit(Boolean canEdit) { this.canEdit = canEdit; }
}