package org.example.rest.room;

import jakarta.persistence.*;
import lombok.*;
import org.example.rest.hotel.Hotel;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "rooms")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Room {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "hotel_id", nullable = false) private Hotel hotel;
    @Column(name = "cancellation_policy_id") private Long cancellationPolicyId;
    @Column(length = 100) private String name;
    @Enumerated(EnumType.STRING) @Column(name = "room_type", nullable = false, length = 30) private RoomType roomType;
    @Column(nullable = false) private Integer maxCapacity;
    @Column(nullable = false) private Integer totalRooms;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal basePrice;
    @Column(nullable = false) @Builder.Default private Boolean active = true;
    @CreatedDate @Column(nullable = false, updatable = false) private LocalDateTime createdAt;
    @LastModifiedDate @Column(nullable = false) private LocalDateTime updatedAt;
}
