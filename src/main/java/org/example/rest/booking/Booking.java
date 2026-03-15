package org.example.rest.booking;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.example.rest.booking.CancellationPolicyName;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long hotelId;

    private Long roomTypeId;

    private Integer numberOfGuests;

    @Enumerated(EnumType.STRING)
    private BookingStatus status;

    private Double totalPrice;

    private LocalDateTime bookingDate;

    @Column(name = "check_in_date")
    private LocalDate checkInDate;

    @Column(name = "check_out_date")
    private LocalDate checkOutDate;

    //  Embedded cancellation policy API

    @Enumerated(EnumType.STRING)
    @Column(name = "cancellation_policy_name", length = 50)
    private CancellationPolicyName cancellationPolicyName;

    @Column(name = "cancellation_policy_description", columnDefinition = "TEXT")
    private String cancellationPolicyDescription;

    // how many days before check-in the guest must cancel to get a refund
    @Column(name = "cancellation_days_before_checkin")
    private Integer cancellationDaysBeforeCheckin;

    // percentage of totalPrice to refund if cancelled in time (0.00 - 100.00)
    @Column(name = "cancellation_refund_percentage", precision = 5, scale = 2)
    private BigDecimal cancellationRefundPercentage;

    // calculated and stored when cancel() is called
    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;


}