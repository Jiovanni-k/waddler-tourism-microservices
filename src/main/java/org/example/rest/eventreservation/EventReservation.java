package org.example.rest.eventreservation;
// i do not think i will use all the fields here, i will remove whatever i do not use later on.
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "event_reservations", indexes = {
        @Index(name = "idx_event_reservations_hotel_date", columnList = "hotel_id, start_date_time"),
        @Index(name = "idx_event_reservations_user_id", columnList = "user_id"),
        @Index(name = "idx_event_reservations_booking_id", columnList = "booking_id"),
        @Index(name = "idx_event_reservations_status", columnList = "status"),
        @Index(name = "idx_event_reservations_event_type", columnList = "event_type")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class EventReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Reservation code is required")
    @Column(name = "reservation_code", nullable = false, unique = true, length = 20)
    private String reservationCode;

    @NotNull(message = "Hotel ID is required")
    @Column(name = "hotel_id", nullable = false)
    private Long hotelId;

    @NotNull(message = "User ID is required")
    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "booking_id")
    private Long bookingId;

    @NotNull(message = "Event type is required")
    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false, length = 20)
    private EventType eventType;

    @NotBlank(message = "Event name is required")
    @Column(name = "event_name", nullable = false, length = 255)
    private String eventName;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @NotNull(message = "Start date and time is required")
    @Column(name = "start_date_time", nullable = false)
    private LocalDateTime startDateTime;

    @NotNull(message = "End date and time is required")
    @Column(name = "end_date_time", nullable = false)
    private LocalDateTime endDateTime;

    @NotNull(message = "Participants count is required")
    @Min(value = 1, message = "Participants count must be at least 1")
    @Max(value = 100, message = "Participants count cannot exceed 100")
    @Column(name = "participants_count", nullable = false)
    private Integer participantsCount = 1;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.00", message = "Total amount must be 0 or greater")
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3, message = "Currency must be a 3-letter ISO code")
    @Column(nullable = false, length = 3)
    private String currency = "USD";

    @DecimalMin(value = "0.00", message = "Discount percentage must be between 0 and 100")
    @DecimalMax(value = "100.00", message = "Discount percentage must be between 0 and 100")
    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", length = 20)
    private DifficultyLevel difficultyLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_restriction", length = 20)
    private AgeRestriction ageRestriction = AgeRestriction.ALL_AGES;

    @Min(value = 0, message = "Minimum age must be 0 or greater")
    @Column(name = "min_age")
    private Integer minAge;

    @Column(name = "meeting_point", length = 255)
    private String meetingPoint;

    @Column(name = "what_to_bring", columnDefinition = "TEXT")
    private String whatToBring;

    @Column(name = "included_services", columnDefinition = "TEXT")
    private String includedServices;

    @Column(name = "excluded_services", columnDefinition = "TEXT")
    private String excludedServices;

    @Column(name = "weather_dependent")
    private Boolean weatherDependent = false;

    @Column(name = "insurance_required")
    private Boolean insuranceRequired = false;

    @Column(name = "guide_name", length = 100)
    private String guideName;

    @Column(name = "guide_phone", length = 20)
    private String guidePhone;

    @Column(name = "emergency_contact", length = 20)
    private String emergencyContact;

    @Column(name = "special_requests", columnDefinition = "TEXT")
    private String specialRequests;

    @NotNull(message = "Status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventReservationStatus status = EventReservationStatus.PENDING;

    @Column(name = "checked_in_at")
    private LocalDateTime checkedInAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
