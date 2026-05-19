package org.example.rest.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingConfirmedMessage {
    private String messageId;
    private Long bookingId;
    private Long userId;
    private Long roomId;
    private String hotelName;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private Integer numberOfGuests;
    private Double totalPrice;
    private LocalDateTime bookingDate;
    private String userEmail;
    private String recipientName;
}
