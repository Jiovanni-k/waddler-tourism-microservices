package org.example.rest.booking;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequestDto {

    @NotNull
    private Long userId;

    @NotNull
    private Long hotelId;

    @NotBlank
    private Long roomTypeId;

    @Min(1)
    private Integer numberOfGuests;

    @Positive
    private Double totalPrice;

    private Long cancellationPolicyId; // this can be null becasue not every booking needs a cancelationpolicy
}