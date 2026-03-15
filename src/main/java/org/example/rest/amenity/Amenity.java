package org.example.rest.amenity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.example.rest.hotel.Hotel;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "amenities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Amenity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;          // e.g. "Outdoor Pool"

    @Column(length = 255)
    private String description;   // e.g. "Heated outdoor pool open 24/7"

    @Column(length = 50)
    private String iconCode;      // e.g. "pool", "wifi", "gym"

    @Column(length = 50)
    private String category;      // e.g. "Wellness", "Connectivity", "Dining"

    @ManyToMany(mappedBy = "amenities")
    @JsonIgnore
    @Builder.Default
    private Set<Hotel> hotels = new HashSet<>();
}