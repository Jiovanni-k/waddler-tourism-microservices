package org.example.rest.booking;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
//This class is what the admin will enter when creating a new cancellation policy. It includes the name, description, days before check-in, and refund percentage for the policy.
// The validation annotations ensure that the required fields are provided and that the values are within acceptable ranges.
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingPolicyRequestDto {

    @NotNull(message = "Policy name is required")
    private CancellationPolicyName cancellationPolicyName;

    private String cancellationPolicyDescription;

    @NotNull(message = "Days before check-in is required")
    @Min(value = 0, message = "Days before check-in must be 0 or greater")
    private Integer cancellationDaysBeforeCheckin;

    @NotNull(message = "Refund percentage is required")
    @DecimalMin(value = "0.00", message = "Refund percentage must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "Refund percentage must be between 0 and 100")
    private BigDecimal cancellationRefundPercentage;
}