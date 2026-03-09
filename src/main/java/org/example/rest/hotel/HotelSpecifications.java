package org.example.rest.hotel;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.example.rest.tablereservation.TableReservation;
import org.springframework.data.jpa.domain.Specification;
public class HotelSpecifications {

    public static Specification<Hotel> hasCity(String city) {
        return (root, query, cb) ->
                city == null || city.isBlank() ? null : cb.equal(cb.lower(root.get("city")), city.toLowerCase());
    }

    public static Specification<Hotel> hasStatus(HotelStatus status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Hotel> searchQ(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return null;
            String like = "%" + q.toLowerCase() + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("name")), like),
                    cb.like(cb.lower(root.get("description")), like),
                    cb.like(cb.lower(root.get("address")), like)
            );
        };
    }

    public static Specification<Hotel> isNotFull() {
        return (root, query, cb) -> cb.or(
                cb.isNull(root.get("capacityAvailable")),
                cb.greaterThan(root.get("capacityAvailable"), 0)
        );
    }

    public static Specification<Hotel> hasReservations(Boolean hasReservations) {
        return (root, query, cb) -> {
            if (hasReservations == null) return null;
            Join<Hotel, TableReservation> join = root.join("tableReservations", JoinType.LEFT);
            query.distinct(true);
            return hasReservations
                    ? cb.isNotNull(join.get("id"))
                    : cb.isNull(join.get("id"));
        };
    }
}
