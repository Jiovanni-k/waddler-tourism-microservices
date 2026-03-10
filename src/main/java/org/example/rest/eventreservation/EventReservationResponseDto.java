package org.example.rest.eventreservation;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class EventReservationResponseDto {

    private Long id;
    private String reservationCode;

    // event info
    private Long eventId;
    private String eventTitle;

    private EventType eventType;
    private Integer participantsCount;
    private BigDecimal totalAmount;
    private String currency;
    private BigDecimal discountPercentage;

    private DifficultyLevel difficultyLevel;
    private AgeRestriction ageRestriction;
    private Integer minAge;

    private String meetingPoint;
    private String whatToBring;
    private String includedServices;
    private String excludedServices;

    private Boolean weatherDependent;
    private Boolean insuranceRequired;

    private String guideName;
    private String guidePhone;
    private String emergencyContact;
    private String specialRequests;

    private EventReservationStatus status;
    private LocalDateTime checkedInAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}