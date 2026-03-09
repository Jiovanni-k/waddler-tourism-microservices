package org.example.rest.booking;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {

    private Long id;
    private Long userId;
    private Long hotelId;
    private Long roomTypeId;
    private Integer numberOfGuests;
    private LocalDateTime bookingDate;
    private BookingStatus status;
    private Double totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long cancellationPolicyId;
    private String cancellationPolicyName;
    private BigDecimal cancellationRefundPercentage;

}