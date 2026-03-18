package org.example.rest.booking;

import lombok.*;
import org.example.rest.cancellationpolicy.CancellationPolicyName;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {

    private Long id;
    private Long userId;

    // room type info
    private Long roomTypeId;
    private String roomTypeName;

    // hotel info — accessible via roomType
    private Long hotelId;
    private String hotelName;

    private Integer numberOfGuests;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private LocalDateTime bookingDate;
    private BookingStatus status;
    private Double totalPrice;

    // embedded cancellation policy snapshot
    private CancellationPolicyName cancellationPolicyName;
    private String cancellationPolicyDisplayName;
    private String cancellationPolicyDescription;
    private Integer cancellationDaysBeforeCheckin;
    private BigDecimal cancellationRefundPercentage;

    // populated only after cancellation
    private BigDecimal refundAmount;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}