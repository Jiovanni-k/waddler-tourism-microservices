package org.example.rest.hotel;

import org.springframework.data.jpa.domain.Specification;

import java.util.Objects;

public class HotelSpecifications {

    public static Specification<Hotel> hasCity(String city) {
        return (root, query, cb) ->
                Objects.isNull(city) || city.isBlank() ? null : cb.equal(cb.lower(root.get("city")), city.toLowerCase());
    }

    public static Specification<Hotel> hasStatus(HotelStatus status) {
        return (root, query, cb) -> Objects.isNull(status) ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Hotel> searchQ(String q) {
        return (root, query, cb) -> {
            if (Objects.isNull(q) || q.isBlank()) return null;
            String like = "%" + q.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), like),
                    cb.like(cb.lower(root.get("description")), like),
                    cb.like(cb.lower(root.get("address")), like)
            );
        };
    }

}