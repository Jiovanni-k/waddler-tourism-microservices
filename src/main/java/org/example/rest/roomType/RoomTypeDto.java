package org.example.rest.roomType;

import lombok.*;
import java.math.BigDecimal;

/**
 * STUB — Full implementation owned by the RoomType module team.
 */
public class RoomTypeDto {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class SummaryResponse {
        private Long id;
        private String name;
        private Integer maxCapacity;
        private Integer totalRooms;
        private BigDecimal basePrice;
        private String bedType;
        private Boolean active;
    }
}