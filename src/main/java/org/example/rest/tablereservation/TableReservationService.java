package org.example.rest.tablereservation;

import org.example.rest.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

public interface TableReservationService {

    TableReservationResponseDto create(Long hotelId, Long userId, TableReservationRequestDto dto);

    TableReservationResponseDto getById(Long hotelId, Long id);

    PagedResponse<TableReservationResponseDto> list(
            Long hotelId,
            TableReservationStatus status,
            TableType tableType,
            SpecialOccasion specialOccasion,
            Integer minGuests,
            Integer maxGuests,
            LocalDateTime from,
            LocalDateTime to,
            String tableNumber,
            Pageable pageable
    );

    TableReservationResponseDto update(Long hotelId, Long id, TableReservationRequestDto dto);

    TableReservationResponseDto confirm(Long hotelId, Long id);

    TableReservationResponseDto cancel(Long hotelId, Long id);

    TableReservationResponseDto complete(Long hotelId, Long id);

    TableReservationResponseDto noShow(Long hotelId, Long id);

    void delete(Long hotelId, Long id);
}