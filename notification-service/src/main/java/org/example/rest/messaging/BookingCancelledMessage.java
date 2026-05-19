package org.example.rest.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingCancelledMessage {
    private String messageId;
    private Long bookingId;
    private Long userId;
    private String hotelName;
    private BigDecimal refundAmount;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private String userEmail;
    private String recipientName;
}
