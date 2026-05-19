package org.example.rest.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BookingCreatedMessage implements Serializable {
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
}
