package org.example.rest.amenity;

import lombok.*;

/**
 * STUB — Full implementation owned by the Amenity module team.
 */
public class AmenityDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private String iconCode;
        private String category;
    }
}