package org.example.rest.hotel;

import lombok.*;
import org.example.rest.tablereservation.TableReservation;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@EqualsAndHashCode
public class HotelResponseDto {

    private Long id;
    private String name;
    private String description;
    private Integer stars;

    private String city;
    private String address;
    private Double latitude;
    private Double longitude;

    private List<String> photos;
    private String licenseDocument;

    private HotelStatus status;

    private Integer capacityTotal;
    private Integer capacityAvailable;

    private Double avgRating;
    private Integer reviewsCount;

    private Long createdBy;
    private Instant createdAt;
    private Instant updatedAt;

    private List<TableReservation> tableReservations;
}