package org.example.rest.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingCancellationDeniedMessage implements Serializable {
    private String messageId;
    private Long bookingId;
    private Long userId;
    private String hotelName;
    private long daysUntilCheckIn;
    private Integer requiredDaysNotice;
    private LocalDate checkInDate;
}
