package org.example.rest.tablereservation;

import lombok.RequiredArgsConstructor;
import org.example.rest.hotel.Hotel;
import org.example.rest.hotel.HotelNotFoundException;
import org.example.rest.hotel.HotelRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TableReservationServiceImpl implements TableReservationService {

    private final TableReservationRepository repository;
    private final TableReservationMapper mapper;
    private final HotelRepository hotelRepository;

    @Override
    public TableReservationResponseDto create(Long hotelId, TableReservationRequestDto dto) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));

        // conflict detection — prevent double booking of the same table at the same time
        if (dto.getTableNumber() != null) {
            boolean conflict = repository.existsByHotelIdAndReservationDateTimeAndTableNumberAndStatusNot(
                    hotelId,
                    dto.getReservationDateTime(),
                    dto.getTableNumber(),
                    TableReservationStatus.CANCELLED
            );
            if (conflict) {
                throw new TableReservationForbiddenActionException(
                        "Table " + dto.getTableNumber() + " is already reserved at " + dto.getReservationDateTime()
                );
            }
        }

        TableReservation reservation = mapper.toEntity(dto, hotel);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public TableReservationResponseDto getById(Long hotelId, Long id) {
        // verify hotel exists
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);

        TableReservation reservation = repository.findById(id)
                .orElseThrow(() -> new TableReservationNotFoundException(id));

        // make sure this reservation actually belongs to this hotel
        if (!reservation.getHotel().getId().equals(hotelId))
            throw new TableReservationNotFoundException(id);

        return mapper.toResponseDto(reservation);
    }

    @Override
    public Page<TableReservationResponseDto> getAll(
            Long hotelId,
            TableReservationStatus status,
            TableType tableType,
            SpecialOccasion specialOccasion,
            Integer minGuests,
            Integer maxGuests,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable) {

        // verify hotel exists
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);

        Specification<TableReservation> spec = Specification
                .where(TableReservationSpecification.hasHotelId(hotelId))
                .and(TableReservationSpecification.hasStatus(status))
                .and(TableReservationSpecification.hasTableType(tableType))
                .and(TableReservationSpecification.hasSpecialOccasion(specialOccasion))
                .and(TableReservationSpecification.hasGuestCountGreaterThanOrEqual(minGuests))
                .and(TableReservationSpecification.hasGuestCountLessThanOrEqual(maxGuests))
                .and(TableReservationSpecification.reservationAfter(from))
                .and(TableReservationSpecification.reservationBefore(to))
                .and(TableReservationSpecification.hasTableNumber(null));

        return repository.findAll(spec, pageable).map(mapper::toResponseDto);
    }

    @Override
    public TableReservationResponseDto update(Long hotelId, Long id, TableReservationRequestDto dto) {
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);

        TableReservation reservation = repository.findById(id)
                .orElseThrow(() -> new TableReservationNotFoundException(id));

        if (!reservation.getHotel().getId().equals(hotelId))
            throw new TableReservationNotFoundException(id);

        if (reservation.getStatus() == TableReservationStatus.CANCELLED
                || reservation.getStatus() == TableReservationStatus.COMPLETED) {
            throw new TableReservationForbiddenActionException(
                    "Cannot update a reservation with status: " + reservation.getStatus().getDisplayName()
            );


        }

        // re-check conflict if table number or date changed
        if (dto.getTableNumber() != null) {
            boolean conflict = repository
                    .existsByHotelIdAndReservationDateTimeAndTableNumberAndStatusNotAndIdNot(
                            hotelId,
                            dto.getReservationDateTime(),
                            dto.getTableNumber(),
                            TableReservationStatus.CANCELLED,
                            id
                    );
            if (conflict) {
                throw new TableReservationForbiddenActionException(
                        "Table " + dto.getTableNumber() + " is already reserved at " + dto.getReservationDateTime()
                );
            }
        }

        reservation.setGuestCount(dto.getGuestCount());
        reservation.setReservationDateTime(dto.getReservationDateTime());
        reservation.setDurationMinutes(dto.getDurationMinutes() != null ? dto.getDurationMinutes() : reservation.getDurationMinutes());
        reservation.setSpecialOccasion(dto.getSpecialOccasion());
        reservation.setTableNumber(dto.getTableNumber());
        reservation.setTableType(dto.getTableType());
        reservation.setPreOrderItems(dto.getPreOrderItems());
        reservation.setDietaryRestrictions(dto.getDietaryRestrictions());

        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public TableReservationResponseDto confirm(Long hotelId, Long id) {
        TableReservation reservation = findAndValidateOwnership(hotelId, id);
        if (reservation.getStatus() != TableReservationStatus.PENDING)
            throw new TableReservationForbiddenActionException("Only pending reservations can be confirmed");
        reservation.setStatus(TableReservationStatus.CONFIRMED);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public TableReservationResponseDto cancel(Long hotelId, Long id) {
        TableReservation reservation = findAndValidateOwnership(hotelId, id);
        if (reservation.getStatus() == TableReservationStatus.COMPLETED)
            throw new TableReservationForbiddenActionException("Completed reservations cannot be cancelled");
        if (reservation.getStatus() == TableReservationStatus.CANCELLED)
            throw new TableReservationForbiddenActionException("Reservation is already cancelled");
        reservation.setStatus(TableReservationStatus.CANCELLED);
        reservation.setCancelledAt(LocalDateTime.now());
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public TableReservationResponseDto complete(Long hotelId, Long id) {
        TableReservation reservation = findAndValidateOwnership(hotelId, id);
        if (reservation.getStatus() != TableReservationStatus.CONFIRMED)
            throw new TableReservationForbiddenActionException("Only confirmed reservations can be completed");
        reservation.setStatus(TableReservationStatus.COMPLETED);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public TableReservationResponseDto noShow(Long hotelId, Long id) {
        TableReservation reservation = findAndValidateOwnership(hotelId, id);
        if (reservation.getStatus() != TableReservationStatus.CONFIRMED)
            throw new TableReservationForbiddenActionException("Only confirmed reservations can be marked as no-show");
        reservation.setStatus(TableReservationStatus.NO_SHOW);
        return mapper.toResponseDto(repository.save(reservation));
    }

    @Override
    public void delete(Long hotelId, Long id) {
        TableReservation reservation = findAndValidateOwnership(hotelId, id);
        repository.delete(reservation);
    }

    // private helper — finds the reservation and verifies it belongs to the given hotel
    private TableReservation findAndValidateOwnership(Long hotelId, Long id) {
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);
        TableReservation reservation = repository.findById(id)
                .orElseThrow(() -> new TableReservationNotFoundException(id));
        if (!reservation.getHotel().getId().equals(hotelId))
            throw new TableReservationNotFoundException(id);
        return reservation;
    }
}