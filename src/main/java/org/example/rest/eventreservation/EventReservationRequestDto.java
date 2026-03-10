package org.example.rest.eventreservation;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class EventReservationRequestDto {

    @NotNull(message = "Event type is required")
    private EventType eventType;

    @NotNull(message = "Participants count is required")
    @Min(value = 1, message = "Participants count must be at least 1")
    @Max(value = 100, message = "Participants count cannot exceed 100")
    private Integer participantsCount = 1;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.00", message = "Total amount must be 0 or greater")
    private BigDecimal totalAmount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
    private String currency = "USD";

    @DecimalMin(value = "0.00", message = "Discount percentage must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "Discount percentage must be between 0 and 100")
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    private AgeRestriction ageRestriction = AgeRestriction.ALL_AGES;

    @Min(value = 0, message = "Minimum age must be 0 or greater")
    private Integer minAge;

    @Size(max = 255, message = "Meeting point must not exceed 255 characters")
    private String meetingPoint;

    private String specialRequests;
}