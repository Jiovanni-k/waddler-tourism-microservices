package org.example.rest.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingCancelledMessage implements Serializable {
    private String messageId;
    private Long bookingId;
    private Long userId;
    private String hotelName;
    private BigDecimal refundAmount;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
}
