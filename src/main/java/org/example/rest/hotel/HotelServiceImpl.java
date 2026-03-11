package org.example.rest.hotel;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.rest.amenity.AmenityRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final AmenityRepository amenityRepository;

    // ── CREATE ────────────────────────────────────────────────────────────────

    @Override
    public HotelResponseDto.DetailResponse createHotel(HotelRequestDto.CreateRequest request, Long managerId) {
        Hotel hotel = HotelMapper.toEntity(request);
        hotel.setManagerId(managerId);
        hotel.setStatus(HotelStatus.ACTIVE);

        if (request.getAmenityIds() != null) {
            amenityRepository.findAllById(request.getAmenityIds())
                    .forEach(hotel::addAmenity);
        }

        Hotel saved = hotelRepository.save(hotel);
        log.info("Hotel created: id={}, name={}, manager={}", saved.getId(), saved.getName(), managerId);
        return HotelMapper.toDetailResponse(saved);
    }

    // ── UPDATE ────────────────────────────────────────────────────────────────

    @Override
    public HotelResponseDto.DetailResponse updateHotel(Long hotelId,
                                                       HotelRequestDto.UpdateRequest request,
                                                       Long managerId) {
        Hotel hotel = findAndVerifyOwner(hotelId, managerId);

        HotelMapper.applyUpdate(request, hotel);

        if (request.getAmenityIds() != null) {
            hotel.getAmenities().clear();
            amenityRepository.findAllById(request.getAmenityIds())
                    .forEach(hotel::addAmenity);
        }

        return HotelMapper.toDetailResponse(hotelRepository.save(hotel));
    }

    // ── DELETE ────────────────────────────────────────────────────────────────

    @Override
    public void deleteHotel(Long hotelId, Long managerId) {
        Hotel hotel = findAndVerifyOwner(hotelId, managerId);
        hotel.setStatus(HotelStatus.INACTIVE); // soft delete
        hotelRepository.save(hotel);
        log.info("Hotel soft-deleted: id={}", hotelId);
    }

    // ── READ ──────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public HotelResponseDto.DetailResponse getHotelById(Long hotelId) {
        return HotelMapper.toDetailResponse(findById(hotelId));
    }

    @Override
    @Transactional
    public Page<HotelResponseDto.SummaryResponse> listHotels(String city, Integer minStars,
                                                             BigDecimal minRating, Pageable pageable) {
        return hotelRepository
                .findWithFilters(city, minStars, minRating, pageable)
                .map(HotelMapper::toSummaryResponse);
    }

    @Override
    @Transactional
    public Page<HotelResponseDto.SummaryResponse> searchHotels(String query, Pageable pageable) {
        return hotelRepository.searchByNameOrCity(query, pageable)
                .map(HotelMapper::toSummaryResponse);
    }

    @Override
    @Transactional
    public List<HotelResponseDto.SummaryResponse> findNearbyHotels(double lat, double lng, double radiusKm) {
        return hotelRepository.findNearby(lat, lng, radiusKm)
                .stream().map(HotelMapper::toSummaryResponse).toList();
    }

    @Override
    @Transactional
    public List<HotelResponseDto.SummaryResponse> getHotelsByManager(Long managerId) {
        return hotelRepository.findByManagerId(managerId)
                .stream().map(HotelMapper::toSummaryResponse).toList();
    }

    @Override
    public void refreshAverageRating(Long hotelId) {
        // Placeholder — the Review module will call this after computing the new average.
        log.debug("refreshAverageRating called for hotelId={}", hotelId);
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private Hotel findById(Long hotelId) {
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new EntityNotFoundException("Hotel not found: " + hotelId));
    }

    private Hotel findAndVerifyOwner(Long hotelId, Long managerId) {
        Hotel hotel = findById(hotelId);
        if (!hotel.getManagerId().equals(managerId)) {
            throw new AccessDeniedException("You do not manage hotel " + hotelId);
        }
        return hotel;
    }
}