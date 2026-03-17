package org.example.rest.contact;

import lombok.*;
import java.time.LocalDateTime;

public class ContactResponseDto {

    // ── What the USER sees ────────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserView {
        private String subject;
        private String message;
        private ContactCategory category;
        private ContactStatus status;
        private String resolutionMessage;  // null until resolved
        private LocalDateTime createdAt;
    }

    // ── What the ADMIN sees ───────────────────────────────────────────────────

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminView {
        private Long id;
        private Long userId;
        private String senderName;
        private String senderEmail;
        private String subject;
        private String message;
        private ContactCategory category;
        private ContactStatus status;
        private ContactPriority priority;
        private String adminNotes;
        private String resolutionMessage;
        private Long resolvedBy;
        private LocalDateTime resolvedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}