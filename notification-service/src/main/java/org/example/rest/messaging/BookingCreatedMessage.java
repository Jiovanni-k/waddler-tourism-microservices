package org.example.rest.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingCreatedMessage {
    private String messageId;
    private Long bookingId;
    private Long userId;
    private Long roomId;
    private String hotelName;
    private Long managerId;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfGuests;
    private Double totalPrice;
    private String bookingStatus;
    private LocalDateTime bookingDate;
    /** Populated if booking-service resolves user email; may be null. */
    private String userEmail;
    private String recipientName;
}
