package org.example.rest.hotel;

public class HotelSummaryDto {
    private Long id;
    private String name;
    private String city;
    private Double avgRating;
    private Integer reviewsCount;
    private HotelStatus status;

    private Integer capacityTotal;
    private Integer capacityAvailable;

    public HotelSummaryDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(Double avgRating) {
        this.avgRating = avgRating;
    }

    public Integer getReviewsCount() {
        return reviewsCount;
    }

    public void setReviewsCount(Integer reviewsCount) {
        this.reviewsCount = reviewsCount;
    }

    public HotelStatus getStatus() {
        return status;
    }

    public void setStatus(HotelStatus status) {
        this.status = status;
    }

    public Integer getCapacityTotal() {
        return capacityTotal;
    }

    public void setCapacityTotal(Integer capacityTotal) {
        this.capacityTotal = capacityTotal;
    }

    public Integer getCapacityAvailable() {
        return capacityAvailable;
    }

    public void setCapacityAvailable(Integer capacityAvailable) {
        this.capacityAvailable = capacityAvailable;
    }
}
