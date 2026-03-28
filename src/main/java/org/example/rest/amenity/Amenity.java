package org.example.rest.amenity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.example.rest.hotel.Hotel;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "amenities") //check this error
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
    private String name;

    @Column(length = 255)
    private String description;

    @Column(length = 50)
    private String iconCode;

    @Column(length = 50)
    private String category;

    @ManyToMany(mappedBy = "amenities")
    @JsonIgnore
    @Builder.Default
    private Set<Hotel> hotels = new HashSet<>();
}