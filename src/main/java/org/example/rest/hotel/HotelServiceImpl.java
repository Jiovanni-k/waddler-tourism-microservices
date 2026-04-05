package org.example.rest.hotel;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.rest.amenity.AmenityDto;
import org.example.rest.amenity.AmenityMapper;
import org.example.rest.amenity.AmenityRepository;
import org.example.rest.security.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class HotelServiceImpl implements HotelService {

    private final HotelRepository hotelRepository;
    private final AmenityRepository amenityRepository;

    @Override
    public HotelResponseDto.DetailResponse createHotel(HotelRequestDto.CreateRequest request, Long managerId) {
        Hotel hotel = HotelMapper.toEntity(request);
        hotel.setManagerId(managerId);

        hotel.setStatus(HotelStatus.PENDING_APPROVAL);

        if (Objects.nonNull(request.getAmenityIds())) {
            amenityRepository.findAllById(request.getAmenityIds())
                    .forEach(hotel::addAmenity);
        }

        Hotel saved = hotelRepository.save(hotel);
        log.info("Hotel created: id={}, name={}, managerId={}, status=PENDING_APPROVAL",
                saved.getId(), saved.getName(), managerId);
        return HotelMapper.toDetailResponse(saved);
    }

    @Override
    public HotelResponseDto.DetailResponse updateHotel(Long hotelId,
                                                       HotelRequestDto.UpdateRequest request,
                                                       Long managerId) {
        Hotel hotel = findAndVerifyOwnerOrAdmin(hotelId, managerId);
        HotelMapper.applyUpdate(request, hotel);

        if (Objects.nonNull(request.getAmenityIds())) {
            hotel.getAmenities().clear();
            amenityRepository.findAllById(request.getAmenityIds())
                    .forEach(hotel::addAmenity);
        }

        log.info("Hotel updated: id={}, updatedBy={}", hotelId, managerId);
        return HotelMapper.toDetailResponse(hotelRepository.save(hotel));
    }

    @Override
    public void deleteHotel(Long hotelId, Long managerId) {
        Hotel hotel = findAndVerifyOwnerOrAdmin(hotelId, managerId);
        hotel.setStatus(HotelStatus.INACTIVE);
        hotelRepository.save(hotel);
        log.info("Hotel soft-deleted: id={}, deletedBy={}", hotelId, managerId);
    }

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
    public List<HotelResponseDto.SummaryResponse> getHotelsByManager(Long managerId) {
        return hotelRepository.findByManagerId(managerId)
                .stream().map(HotelMapper::toSummaryResponse).toList();
    }

    @Override
    public HotelResponseDto.DetailResponse approveHotel(Long hotelId) {
        Hotel hotel = findById(hotelId);
        if (!Objects.equals(hotel.getStatus(), HotelStatus.PENDING_APPROVAL)) {
            throw new IllegalStateException(
                    "Cannot approve hotel " + hotelId + " — current status: " + hotel.getStatus());
        }
        hotel.setStatus(HotelStatus.ACTIVE);
        log.info("Hotel approved by admin: id={}, managerId={}", hotelId, hotel.getManagerId());
        return HotelMapper.toDetailResponse(hotelRepository.save(hotel));
    }

    @Override
    public HotelResponseDto.DetailResponse reactivateHotel(Long hotelId) {
        Hotel hotel = findById(hotelId);
        if (!Objects.equals(hotel.getStatus(), HotelStatus.SUSPENDED))
            throw new IllegalStateException("Only SUSPENDED hotels can be reactivated");
        hotel.setStatus(HotelStatus.ACTIVE);
        log.info("Reactivated hotel id={}", hotelId);
        return HotelMapper.toDetailResponse(hotelRepository.save(hotel));
    }

    @Override
    public HotelResponseDto.DetailResponse suspendHotel(Long hotelId) {
        Hotel hotel = findById(hotelId);
        hotel.setStatus(HotelStatus.SUSPENDED);
        log.info("Hotel suspended by admin: id={}, managerId={}", hotelId, hotel.getManagerId());
        return HotelMapper.toDetailResponse(hotelRepository.save(hotel));
    }

    @Override
    @Transactional
    public List<HotelResponseDto.SummaryResponse> getPendingHotels() {
        return hotelRepository.findAllByStatus(HotelStatus.PENDING_APPROVAL)
                .stream().map(HotelMapper::toSummaryResponse).toList();
    }

    @Override
    public void refreshAverageRating(Long hotelId) {
        log.debug("refreshAverageRating called for hotelId={}", hotelId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AmenityDto> getHotelAmenities(Long hotelId) {
        Hotel hotel = findById(hotelId);
        return hotel.getAmenities().stream()
                .map(AmenityMapper::toDto)
                .toList();
    }

    private Hotel findById(Long hotelId) {
        return hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));
    }

    private Hotel findAndVerifyOwnerOrAdmin(Long hotelId, Long callerId) {
        Hotel hotel = findById(hotelId);
        String role = SecurityUtil.getCurrentUserRole();
        boolean isAdmin = "ADMIN".equals(role);
        if (!isAdmin && !Objects.equals(hotel.getManagerId(), callerId)) {
            log.warn("Access denied: userId={} tried to modify hotel={} owned by managerId={}",
                    callerId, hotelId, hotel.getManagerId());
            throw new AccessDeniedException("You do not manage hotel " + hotelId);
        }
        return hotel;
    }

    @Override
    @Transactional
    public void addPhotoToHotel(Long hotelId, String photoUrl, Long managerId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));
        findAndVerifyOwnerOrAdmin(hotelId, managerId);
        hotel.getGalleryImageUrls().add(photoUrl);
        hotelRepository.save(hotel);
    }
}