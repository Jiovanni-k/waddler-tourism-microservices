package org.example.rest.hotel;

import jakarta.persistence.*;
import lombok.*;
import org.example.rest.amenity.Amenity;
import org.example.rest.cancellationpolicy.CancellationPolicy;
import org.example.rest.roomType.RoomType;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "hotels")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String historicalBackground;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(length = 100)
    private String region;


    @Column(nullable = false)
    private Integer starRating;

    // Cached average — updated by Review module via refreshAverageRating()
    @Column(precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal averageGuestRating = BigDecimal.ZERO;

    @Column(length = 20)
    private String phoneNumber;

    @Column(length = 150)
    private String email;

    @Column(length = 255)
    private String websiteUrl;

    @Column(length = 500)
    private String coverImageUrl;

    @ElementCollection
    @CollectionTable(
            name = "hotel_gallery",
            joinColumns = @JoinColumn(name = "hotel_id")
    )
    @Column(name = "image_url", length = 500)
    @Builder.Default
    private List<String> galleryImageUrls = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private HotelStatus status = HotelStatus.ACTIVE;

    // References the User entity (managed externally)
    @Column(name = "manager_id", nullable = false)
    private Long managerId;

    // Property-level amenities — Hotel owns the join table
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "hotel_amenities",
            joinColumns = @JoinColumn(name = "hotel_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    @Builder.Default
    private Set<Amenity> amenities = new HashSet<>();

    // All room types offered by this hotel
    @OneToMany(mappedBy = "hotel", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RoomType> roomTypes = new ArrayList<>();

    // Cancellation policies defined by this hotel
// No orphanRemoval — deleting a policy does not affect existing bookings (they have snapshots)
    @OneToMany(mappedBy = "hotel", cascade = CascadeType.PERSIST, fetch = FetchType.LAZY)
    @Builder.Default
    private List<CancellationPolicy> cancellationPolicies = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // ── helpers ───────────────────────────────────────────────────────────────

    public void addRoomType(RoomType roomType) {
        roomTypes.add(roomType);
        roomType.setHotel(this);
    }

    public void removeRoomType(RoomType roomType) {
        roomTypes.remove(roomType);
        roomType.setHotel(null);
    }

    public void addAmenity(Amenity amenity) {
        amenities.add(amenity);
        amenity.getHotels().add(this);
    }

    public void removeAmenity(Amenity amenity) {
        amenities.remove(amenity);
        amenity.getHotels().remove(this);
    }
}