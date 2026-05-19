package org.example.rest.notification;

import lombok.RequiredArgsConstructor;
import org.example.rest.messaging.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static org.example.rest.config.RabbitMQConfig.NOTIFICATION_QUEUE;

/**
 * Consumes booking events from the notification queue.
 *
 * Spring dispatches to the correct @RabbitHandler based on the deserialized type
 * (resolved from the __TypeId__ AMQP header set by the booking-service).
 *
 * Idempotency: duplicate messageIds are silently skipped (saveIfNew returns null).
 * On failure: message is NOT requeued — it goes to the DLQ (defaultRequeueRejected = false).
 */
@Component
@RabbitListener(queues = NOTIFICATION_QUEUE)
@RequiredArgsConstructor
public class NotificationListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationListener.class);

    private final NotificationService notificationService;
    private final EmailService emailService;

    // -----------------------------------------------------------------------
    // Handlers — one per message type
    // -----------------------------------------------------------------------

    @RabbitHandler
    public void handleCreated(BookingCreatedMessage msg) {
        log.info("Received BOOKING_CREATED bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());

        Notification saved = notificationService.saveIfNew(Notification.builder()
                .messageId(msg.getMessageId())
                .type(NotificationType.BOOKING_CREATED)
                .bookingId(msg.getBookingId())
                .userId(msg.getUserId())
                .recipientEmail(msg.getUserEmail())
                .recipientName(msg.getRecipientName())
                .hotelName(msg.getHotelName())
                .subject("Booking #" + msg.getBookingId() + " received — pending confirmation")
                .body("Hotel: " + msg.getHotelName()
                        + " | Check-in: " + msg.getCheckInDate()
                        + " | Check-out: " + msg.getCheckOutDate())
                .status(NotificationStatus.SENT)
                .channel(msg.getUserEmail() != null ? NotificationChannel.EMAIL : NotificationChannel.LOG)
                .build());

        if (saved == null) return;
        try {
            emailService.sendBookingCreated(msg);
        } catch (Exception e) {
            log.error("Email failed BOOKING_CREATED bookingId={}: {}", msg.getBookingId(), e.getMessage());
            saved.setStatus(NotificationStatus.FAILED);
            saved.setFailureReason(truncate(e.getMessage()));
        }
    }

    @RabbitHandler
    public void handleConfirmed(BookingConfirmedMessage msg) {
        log.info("Received BOOKING_CONFIRMED bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());

        Notification saved = notificationService.saveIfNew(Notification.builder()
                .messageId(msg.getMessageId())
                .type(NotificationType.BOOKING_CONFIRMED)
                .bookingId(msg.getBookingId())
                .userId(msg.getUserId())
                .recipientEmail(msg.getUserEmail())
                .recipientName(msg.getRecipientName())
                .hotelName(msg.getHotelName())
                .subject("Booking #" + msg.getBookingId() + " confirmed!")
                .body("Hotel: " + msg.getHotelName()
                        + " | Check-in: " + msg.getCheckInDate()
                        + " | Check-out: " + msg.getCheckOutDate())
                .status(NotificationStatus.SENT)
                .channel(msg.getUserEmail() != null ? NotificationChannel.EMAIL : NotificationChannel.LOG)
                .build());

        if (saved == null) return;
        try {
            emailService.sendBookingConfirmed(msg);
        } catch (Exception e) {
            log.error("Email failed BOOKING_CONFIRMED bookingId={}: {}", msg.getBookingId(), e.getMessage());
            saved.setStatus(NotificationStatus.FAILED);
            saved.setFailureReason(truncate(e.getMessage()));
        }
    }

    @RabbitHandler
    public void handleCancelled(BookingCancelledMessage msg) {
        log.info("Received BOOKING_CANCELLED bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());

        Notification saved = notificationService.saveIfNew(Notification.builder()
                .messageId(msg.getMessageId())
                .type(NotificationType.BOOKING_CANCELLED)
                .bookingId(msg.getBookingId())
                .userId(msg.getUserId())
                .recipientEmail(msg.getUserEmail())
                .recipientName(msg.getRecipientName())
                .hotelName(msg.getHotelName())
                .subject("Booking #" + msg.getBookingId() + " cancelled"
                        + (msg.getRefundAmount() != null ? " — refund: $" + msg.getRefundAmount() : ""))
                .body("Hotel: " + msg.getHotelName()
                        + " | Check-in: " + msg.getCheckInDate()
                        + " | Check-out: " + msg.getCheckOutDate()
                        + " | Refund: " + msg.getRefundAmount())
                .status(NotificationStatus.SENT)
                .channel(msg.getUserEmail() != null ? NotificationChannel.EMAIL : NotificationChannel.LOG)
                .build());

        if (saved == null) return;
        try {
            emailService.sendBookingCancelled(msg);
        } catch (Exception e) {
            log.error("Email failed BOOKING_CANCELLED bookingId={}: {}", msg.getBookingId(), e.getMessage());
            saved.setStatus(NotificationStatus.FAILED);
            saved.setFailureReason(truncate(e.getMessage()));
        }
    }

    @RabbitHandler
    public void handleCancellationDenied(BookingCancellationDeniedMessage msg) {
        log.info("Received BOOKING_CANCELLATION_DENIED bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());

        Notification saved = notificationService.saveIfNew(Notification.builder()
                .messageId(msg.getMessageId())
                .type(NotificationType.BOOKING_CANCELLATION_DENIED)
                .bookingId(msg.getBookingId())
                .userId(msg.getUserId())
                .recipientEmail(msg.getUserEmail())
                .recipientName(msg.getRecipientName())
                .hotelName(msg.getHotelName())
                .subject("Cancellation denied for Booking #" + msg.getBookingId()
                        + " — check-in in " + msg.getDaysUntilCheckIn() + " days")
                .body("Hotel: " + msg.getHotelName()
                        + " | Days until check-in: " + msg.getDaysUntilCheckIn()
                        + " | Required notice: " + msg.getRequiredDaysNotice() + " days")
                .status(NotificationStatus.SENT)
                .channel(msg.getUserEmail() != null ? NotificationChannel.EMAIL : NotificationChannel.LOG)
                .build());

        if (saved == null) return;
        try {
            emailService.sendCancellationDenied(msg);
        } catch (Exception e) {
            log.error("Email failed BOOKING_CANCELLATION_DENIED bookingId={}: {}", msg.getBookingId(), e.getMessage());
            saved.setStatus(NotificationStatus.FAILED);
            saved.setFailureReason(truncate(e.getMessage()));
        }
    }

    @RabbitHandler(isDefault = true)
    public void handleUnknown(Object unknown) {
        log.warn("Received unknown message type: {}", unknown != null ? unknown.getClass().getName() : "null");
    }

    private String truncate(String s) {
        if (s == null) return null;
        return s.length() > 500 ? s.substring(0, 500) : s;
    }
}
