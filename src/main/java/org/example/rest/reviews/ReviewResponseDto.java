package org.example.rest.reviews;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class ReviewResponseDto {

    // ── Identity & relations ──────────────────────────────────────────────────

    private Long id;
    private Long reviewerUserId;
    private String reviewerName;        //:ToDo// populated later when User entity exists
    private ReviewTargetType targetType;
    private Long targetId;

    // ── Core ──────────────────────────────────────────────────────────────────

    private Integer rating;
    private String comment;
    private List<String> photos;

    // ── Status & optional ─────────────────────────────────────────────────────

    private ReviewStatus status;
    private LocalDateTime visitDate;
    private String replyFromManager;
    private LocalDateTime replyAt;

    // ── Audit ─────────────────────────────────────────────────────────────────

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ── UI hint — not stored, computed in service ─────────────────────────────

    private Boolean canEdit;
}