package org.example.rest.room;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.amenity.Amenity;
import org.example.rest.amenity.AmenityNotFoundException;
import org.example.rest.amenity.AmenityRepository;
import org.example.rest.cancellationpolicy.CancellationPolicyNotBelongToHotelException;
import org.example.rest.cancellationpolicy.CancellationPolicyRepository;
import org.example.rest.hotel.Hotel;
import org.example.rest.hotel.HotelNotFoundException;
import org.example.rest.hotel.HotelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private static final Logger log = LoggerFactory.getLogger(RoomServiceImpl.class);

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;
    private final HotelRepository hotelRepository;
    private final AmenityRepository amenityRepository;
    private final CancellationPolicyRepository cancellationPolicyRepository;

    @Override
    @Transactional
    public RoomResponseDto create(Long hotelId, RoomRequestDto dto) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));

        // prevent duplicate — same name within the same hotel
        if (dto.getName() != null && roomRepository.existsByHotel_IdAndName(hotelId, dto.getName()))
            throw new DuplicateRoomException(dto.getName(), hotelId);

        // validate cancellation policy belongs to this hotel
        if (dto.getCancellationPolicyId() != null) {
            boolean policyBelongsToHotel = cancellationPolicyRepository
                    .existsByIdAndHotel_Id(dto.getCancellationPolicyId(), hotelId);
            if (!policyBelongsToHotel)
                throw new CancellationPolicyNotBelongToHotelException(
                        dto.getCancellationPolicyId(), hotelId);
        }

        // resolve amenities
        Set<Amenity> amenities = resolveAmenities(dto.getAmenityIds());

        Room room = roomMapper.toEntity(dto, hotel, amenities);
        Room saved = roomRepository.save(room);
        log.info("Created room id={} name='{}' for hotelId={}", saved.getId(), saved.getName(), hotelId);
        return roomMapper.toResponseDto(saved);
    }

    @Override
    public RoomResponseDto getById(Long hotelId, Long id) {
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException(id));
        if (!room.getHotel().getId().equals(hotelId))
            throw new RoomNotBelongToHotelException(id, hotelId);
        return roomMapper.toResponseDto(room);
    }

    @Override
    public PagedResponse<RoomResponseDto> list(
            Long hotelId,
            String name,
            RoomType roomType,
            Boolean active,
            String bedType,
            Integer minCapacity,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Long cancellationPolicyId,
            Pageable pageable) {

        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);

        Specification<Room> spec = Specification
                .where(RoomSpecification.hasHotelId(hotelId))
                .and(RoomSpecification.hasNameContaining(name))
                .and(RoomSpecification.hasRoomType(roomType))
                .and(RoomSpecification.isActive(active))
                .and(RoomSpecification.hasBedType(bedType))
                .and(RoomSpecification.minCapacity(minCapacity))
                .and(RoomSpecification.minPrice(minPrice))
                .and(RoomSpecification.maxPrice(maxPrice))
                .and(RoomSpecification.hasCancellationPolicy(cancellationPolicyId));

        Page<Room> page = roomRepository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(roomMapper::toResponseDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    @Transactional
    public RoomResponseDto update(Long hotelId, Long id, RoomRequestDto dto) {
        Room room = findAndValidateOwnership(hotelId, id);

        // check duplicate name only if name is changing
        if (dto.getName() != null && !dto.getName().equals(room.getName()) &&
                roomRepository.existsByHotel_IdAndName(hotelId, dto.getName()))
            throw new DuplicateRoomException(dto.getName(), hotelId);

        // validate cancellation policy if changing
        if (dto.getCancellationPolicyId() != null) {
            boolean policyBelongsToHotel = cancellationPolicyRepository
                    .existsByIdAndHotel_Id(dto.getCancellationPolicyId(), hotelId);
            if (!policyBelongsToHotel)
                throw new CancellationPolicyNotBelongToHotelException(
                        dto.getCancellationPolicyId(), hotelId);
        }

        room.setName(dto.getName());
        room.setRoomType(dto.getRoomType());
        room.setDescription(dto.getDescription());
        room.setMaxCapacity(dto.getMaxCapacity());
        room.setTotalRooms(dto.getTotalRooms());
        room.setBasePrice(dto.getBasePrice());
        room.setBedType(dto.getBedType());
        room.setCancellationPolicyId(dto.getCancellationPolicyId());
        if (dto.getActive() != null) room.setActive(dto.getActive());

        // update amenities if provided
        if (dto.getAmenityIds() != null)
            room.setAmenities(resolveAmenities(dto.getAmenityIds()));

        log.info("Updated room id={} for hotelId={}", id, hotelId);
        return roomMapper.toResponseDto(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponseDto activate(Long hotelId, Long id) {
        Room room = findAndValidateOwnership(hotelId, id);
        if (Boolean.TRUE.equals(room.getActive()))
            throw new IllegalArgumentException("Room id=" + id + " is already active");
        room.setActive(true);
        log.info("Activated room id={}", id);
        return roomMapper.toResponseDto(roomRepository.save(room));
    }

    @Override
    @Transactional
    public RoomResponseDto deactivate(Long hotelId, Long id) {
        Room room = findAndValidateOwnership(hotelId, id);
        if (Boolean.FALSE.equals(room.getActive()))
            throw new IllegalArgumentException("Room id=" + id + " is already inactive");
        room.setActive(false);
        log.info("Deactivated room id={}", id);
        return roomMapper.toResponseDto(roomRepository.save(room));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private Room findAndValidateOwnership(Long hotelId, Long id) {
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RoomNotFoundException(id));
        if (!room.getHotel().getId().equals(hotelId))
            throw new RoomNotBelongToHotelException(id, hotelId);
        return room;
    }

    private Set<Amenity> resolveAmenities(Set<Long> amenityIds) {
        if (amenityIds == null || amenityIds.isEmpty())
            return new HashSet<>();
        Set<Amenity> amenities = new HashSet<>();
        for (Long amenityId : amenityIds) {
            Amenity amenity = amenityRepository.findById(amenityId)
                    .orElseThrow(() -> new AmenityNotFoundException(amenityId));
            amenities.add(amenity);
        }
        return amenities;
    }
}