package org.example.rest.messaging;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingCancellationDeniedMessage {
    private String messageId;
    private Long bookingId;
    private Long userId;
    private String hotelName;
    private long daysUntilCheckIn;
    private Integer requiredDaysNotice;
    private LocalDate checkInDate;
    private String userEmail;
    private String recipientName;
}
