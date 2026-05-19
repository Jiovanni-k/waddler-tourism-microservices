package org.example.rest.messaging;

import lombok.RequiredArgsConstructor;
import org.example.rest.booking.event.BookingCancellationDeniedEvent;
import org.example.rest.booking.event.BookingCancelledEvent;
import org.example.rest.booking.event.BookingConfirmedEvent;
import org.example.rest.booking.event.BookingCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

/**
 * Relays internal Spring domain events to RabbitMQ after transaction commit.
 * Fires after DB commit so consumers never see uncommitted data.
 * fallbackExecution = true handles events published outside a transaction.
 */
@Component
@RequiredArgsConstructor
public class BookingEventRelay {

    private static final Logger log = LoggerFactory.getLogger(BookingEventRelay.class);

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onBookingCreated(BookingCreatedEvent event) {
        var msg = BookingCreatedMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .bookingId(event.getBooking().getId())
                .userId(event.getBooking().getUserId())
                .roomId(event.getBooking().getRoom() != null ? event.getBooking().getRoom().getId() : null)
                .hotelName(event.getHotelName())
                .managerId(event.getManagerId())
                .checkInDate(event.getBooking().getCheckInDate())
                .checkOutDate(event.getBooking().getCheckOutDate())
                .numberOfGuests(event.getBooking().getNumberOfGuests())
                .totalPrice(event.getBooking().getTotalPrice())
                .bookingStatus(event.getBooking().getStatus() != null ? event.getBooking().getStatus().name() : null)
                .bookingDate(event.getBooking().getBookingDate())
                .build();
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY_CREATED, msg);
        log.info("Published BookingCreatedMessage bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onBookingConfirmed(BookingConfirmedEvent event) {
        var msg = BookingConfirmedMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .bookingId(event.getBooking().getId())
                .userId(event.getBooking().getUserId())
                .roomId(event.getBooking().getRoom() != null ? event.getBooking().getRoom().getId() : null)
                .hotelName(event.getHotelName())
                .checkInDate(event.getBooking().getCheckInDate())
                .checkOutDate(event.getBooking().getCheckOutDate())
                .numberOfGuests(event.getBooking().getNumberOfGuests())
                .totalPrice(event.getBooking().getTotalPrice())
                .bookingDate(event.getBooking().getBookingDate())
                .build();
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY_CONFIRMED, msg);
        log.info("Published BookingConfirmedMessage bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onBookingCancelled(BookingCancelledEvent event) {
        var msg = BookingCancelledMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .bookingId(event.getBooking().getId())
                .userId(event.getBooking().getUserId())
                .hotelName(event.getHotelName())
                .refundAmount(event.getRefundAmount())
                .checkInDate(event.getBooking().getCheckInDate())
                .checkOutDate(event.getBooking().getCheckOutDate())
                .build();
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY_CANCELLED, msg);
        log.info("Published BookingCancelledMessage bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onBookingCancellationDenied(BookingCancellationDeniedEvent event) {
        var msg = BookingCancellationDeniedMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .bookingId(event.getBooking().getId())
                .userId(event.getBooking().getUserId())
                .hotelName(event.getHotelName())
                .daysUntilCheckIn(event.getDaysUntilCheckIn())
                .requiredDaysNotice(event.getBooking().getCancellationDaysBeforeCheckin())
                .checkInDate(event.getBooking().getCheckInDate())
                .build();
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY_CANCELLATION_DENIED, msg);
        log.info("Published BookingCancellationDeniedMessage bookingId={} messageId={}", msg.getBookingId(), msg.getMessageId());
    }
}
