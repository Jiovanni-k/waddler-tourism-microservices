package org.example.rest.hotel;

import org.example.rest.PagedResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class HotelServiceImpl implements HotelService {

    private final HotelRepository repo;

    public HotelServiceImpl(HotelRepository repo) {
        this.repo = repo;
    }

    @Override
    public PagedResponse<HotelSummaryDto> list(String city, String q, HotelStatus status, Boolean hasReservations, Pageable pageable) {
        Specification<Hotel> spec = Specification.where(HotelSpecifications.hasCity(city))
                .and(HotelSpecifications.searchQ(q))
                .and(HotelSpecifications.hasStatus(status))
                .and(HotelSpecifications.isNotFull())
                .and(HotelSpecifications.hasReservations(hasReservations));

        Page<Hotel> page = repo.findAll(spec, pageable);
        Page<HotelSummaryDto> dtoPage = page.map(HotelMapper::toSummaryDto);

        return new PagedResponse<>(
                dtoPage.getContent(),
                dtoPage.getNumber(),
                dtoPage.getSize(),
                dtoPage.getTotalElements(),
                dtoPage.getTotalPages(),
                dtoPage.isLast()
        );
    }

    @Override
    public HotelResponseDto getById(Long id) {
        Hotel h = repo.findById(id).orElseThrow(() -> new HotelNotFoundException(id));
        // If the hotel is full (capacityAvailable != null and <= 0), treat as not found for GET
        if (h.getCapacityAvailable() != null && h.getCapacityAvailable() <= 0) {
            throw new HotelNotFoundException(id);
        }
        return HotelMapper.toDto(h);
    }

    @Override
    public HotelResponseDto createHotel(Long createdBy, HotelRequestDto dto) {
        Hotel h = HotelMapper.toEntity(dto);
        h.setCreatedBy(createdBy);
        Hotel saved = repo.save(h);
        return HotelMapper.toDto(saved);
    }

    @Override
    public HotelResponseDto updateHotel(Long id, HotelRequestDto dto) {
        Hotel h = repo.findById(id).orElseThrow(() -> new HotelNotFoundException(id));
        HotelMapper.apply(dto, h);
        Hotel saved = repo.save(h);
        return HotelMapper.toDto(saved);
    }

    @Override
    public void delete(Long id) {
        Hotel h = repo.findById(id).orElseThrow(() -> new HotelNotFoundException(id));
        repo.delete(h);
    }
}
