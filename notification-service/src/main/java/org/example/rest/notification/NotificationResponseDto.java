package org.example.rest.notification;

import java.time.LocalDateTime;

public record NotificationResponseDto(
        Long id,
        String messageId,
        NotificationType type,
        Long bookingId,
        Long userId,
        String recipientEmail,
        String recipientName,
        String hotelName,
        String subject,
        String body,
        NotificationStatus status,
        NotificationChannel channel,
        String failureReason,
        LocalDateTime createdAt
) {
    public static NotificationResponseDto from(Notification n) {
        return new NotificationResponseDto(
                n.getId(), n.getMessageId(), n.getType(),
                n.getBookingId(), n.getUserId(),
                n.getRecipientEmail(), n.getRecipientName(),
                n.getHotelName(), n.getSubject(), n.getBody(),
                n.getStatus(), n.getChannel(), n.getFailureReason(),
                n.getCreatedAt());
    }
}
