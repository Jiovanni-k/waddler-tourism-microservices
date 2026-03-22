package org.example.rest.amenity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * STUB — Full implementation owned by the Amenity module team.
 */
public interface AmenityRepository extends JpaRepository<Amenity, Long> {
    boolean existsByName(String name);
    Optional<Amenity> findByName(String name);
}