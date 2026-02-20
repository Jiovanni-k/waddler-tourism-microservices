package org.example.rest.events;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events",
        indexes = {
                @Index(name = "idx_events_city", columnList = "city"),
                @Index(name = "idx_events_hotel", columnList = "hotelId"),
                @Index(name = "idx_events_status", columnList = "status"),
                @Index(name = "idx_events_start", columnList = "startDateTime")
        }
)
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long hotelId;
    private Long createdBy;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private EventCategory category;

    @ElementCollection
    @CollectionTable(name = "event_tags", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "tag")
    private List<String> tags = new ArrayList<>();

    // Time & place
    private OffsetDateTime startDateTime;
    private OffsetDateTime endDateTime;
    private String timezone;

    @Enumerated(EnumType.STRING)
    private EventLocationType locationType;

    private String address;
    private String city;

    private Double latitude;
    private Double longitude;

    // Capacity & pricing
    private BigDecimal price;
    private String currency;

    private Integer capacityTotal;

    private Integer maxPerUser;
    private Integer bookingCutoffMinutes;

    // Media & visibility
    @ElementCollection
    @CollectionTable(name = "event_photos", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "photo_url")
    private List<String> photos = new ArrayList<>();

    private String bannerImageUrl;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    private Boolean isFeatured;

    // Rules
    private String cancellationPolicy;
    private Integer refundPercent;
    private Boolean requiresApproval;

    // Ratings
    private Double avgRating;
    private Integer reviewsCount;

    private Instant createdAt;
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
        if (this.status == null) this.status = EventStatus.DRAFT;
        if (this.isFeatured == null) this.isFeatured = false;
        if (this.reviewsCount == null) this.reviewsCount = 0;
        if (this.avgRating == null) this.avgRating = 0.0;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public Event() {}

    // ========================
    // Getters and Setters
    // ========================

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Long getHotelId() { return hotelId; }

    public void setHotelId(Long hotelId) { this.hotelId = hotelId; }

    public Long getCreatedBy() { return createdBy; }

    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }

    public String getTitle() { return title; }

    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public EventCategory getCategory() { return category; }

    public void setCategory(EventCategory category) { this.category = category; }

    public List<String> getTags() { return tags; }

    public void setTags(List<String> tags) { this.tags = tags; }

    public OffsetDateTime getStartDateTime() { return startDateTime; }

    public void setStartDateTime(OffsetDateTime startDateTime) { this.startDateTime = startDateTime; }

    public OffsetDateTime getEndDateTime() { return endDateTime; }

    public void setEndDateTime(OffsetDateTime endDateTime) { this.endDateTime = endDateTime; }

    public String getTimezone() { return timezone; }

    public void setTimezone(String timezone) { this.timezone = timezone; }

    public EventLocationType getLocationType() { return locationType; }

    public void setLocationType(EventLocationType locationType) { this.locationType = locationType; }

    public String getAddress() { return address; }

    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }

    public void setCity(String city) { this.city = city; }

    public Double getLatitude() { return latitude; }

    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }

    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCurrency() { return currency; }

    public void setCurrency(String currency) { this.currency = currency; }

    public Integer getCapacityTotal() { return capacityTotal; }

    public void setCapacityTotal(Integer capacityTotal) { this.capacityTotal = capacityTotal; }

    public Integer getMaxPerUser() { return maxPerUser; }

    public void setMaxPerUser(Integer maxPerUser) { this.maxPerUser = maxPerUser; }

    public Integer getBookingCutoffMinutes() { return bookingCutoffMinutes; }

    public void setBookingCutoffMinutes(Integer bookingCutoffMinutes) { this.bookingCutoffMinutes = bookingCutoffMinutes; }

    public List<String> getPhotos() { return photos; }

    public void setPhotos(List<String> photos) { this.photos = photos; }

    public String getBannerImageUrl() { return bannerImageUrl; }

    public void setBannerImageUrl(String bannerImageUrl) { this.bannerImageUrl = bannerImageUrl; }

    public EventStatus getStatus() { return status; }

    public void setStatus(EventStatus status) { this.status = status; }

    public Boolean getIsFeatured() { return isFeatured; }

    public void setIsFeatured(Boolean isFeatured) { this.isFeatured = isFeatured; }

    public String getCancellationPolicy() { return cancellationPolicy; }

    public void setCancellationPolicy(String cancellationPolicy) { this.cancellationPolicy = cancellationPolicy; }

    public Integer getRefundPercent() { return refundPercent; }

    public void setRefundPercent(Integer refundPercent) { this.refundPercent = refundPercent; }

    public Boolean getRequiresApproval() { return requiresApproval; }

    public void setRequiresApproval(Boolean requiresApproval) { this.requiresApproval = requiresApproval; }

    public Double getAvgRating() { return avgRating; }

    public void setAvgRating(Double avgRating) { this.avgRating = avgRating; }

    public Integer getReviewsCount() { return reviewsCount; }

    public void setReviewsCount(Integer reviewsCount) { this.reviewsCount = reviewsCount; }

    public Instant getCreatedAt() { return createdAt; }

    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }

    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}