package org.example.rest.cancellationpolicy;

import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.hotel.Hotel;
import org.example.rest.hotel.HotelNotFoundException;
import org.example.rest.hotel.HotelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CancellationPolicyServiceImpl implements CancellationPolicyService {

    private static final Logger log = LoggerFactory.getLogger(CancellationPolicyServiceImpl.class);

    private final CancellationPolicyRepository repository;
    private final CancellationPolicyMapper mapper;
    private final HotelRepository hotelRepository;

    @Override
    public CancellationPolicyResponseDto create(Long hotelId, CancellationPolicyRequestDto dto) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new HotelNotFoundException(hotelId));

        // prevent duplicate policy names within the same hotel
        if (repository.findByHotel_IdAndName(hotelId, dto.getName()).isPresent())
            throw new DuplicateCancellationPolicyException(dto.getName().getDisplayName(), hotelId);

        CancellationPolicy policy = mapper.toEntity(dto, hotel);
        CancellationPolicy saved = repository.save(policy);
        log.info("Created cancellation policy id={} for hotelId={}", saved.getId(), hotelId);
        return mapper.toResponseDto(saved);
    }

    @Override
    public CancellationPolicyResponseDto getById(Long hotelId, Long id) {
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);
        CancellationPolicy policy = repository.findById(id)
                .orElseThrow(() -> new CancellationPolicyNotFoundException(id));
        if (!policy.getHotel().getId().equals(hotelId))
            throw new CancellationPolicyNotBelongToHotelException(id, hotelId);
        return mapper.toResponseDto(policy);
    }

    @Override
    public PagedResponse<CancellationPolicyResponseDto> list(
            Long hotelId,
            CancellationPolicyName name,
            Integer minDays,
            Integer maxDays,
            BigDecimal minRefund,
            BigDecimal maxRefund,
            Pageable pageable) {

        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);

        Specification<CancellationPolicy> spec = Specification
                .where(CancellationPolicySpecification.hasHotelId(hotelId))
                .and(CancellationPolicySpecification.hasName(name))
                .and(CancellationPolicySpecification.minDaysBeforeCheckin(minDays))
                .and(CancellationPolicySpecification.maxDaysBeforeCheckin(maxDays))
                .and(CancellationPolicySpecification.minRefundPercentage(minRefund))
                .and(CancellationPolicySpecification.maxRefundPercentage(maxRefund));

        Page<CancellationPolicy> page = repository.findAll(spec, pageable);

        return new PagedResponse<>(
                page.map(mapper::toResponseDto).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }

    @Override
    public CancellationPolicyResponseDto update(Long hotelId, Long id, CancellationPolicyRequestDto dto) {
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);

        CancellationPolicy policy = repository.findById(id)
                .orElseThrow(() -> new CancellationPolicyNotFoundException(id));

        if (!policy.getHotel().getId().equals(hotelId))
            throw new CancellationPolicyNotBelongToHotelException(id, hotelId);

        // if name is changing, make sure the new name is not already taken by another policy in this hotel
        if (!policy.getName().equals(dto.getName()) &&
                repository.findByHotel_IdAndName(hotelId, dto.getName()).isPresent())
            throw new IllegalArgumentException(
                    "A policy with name '" + dto.getName().getDisplayName() + "' already exists for this hotel");

        policy.setName(dto.getName());
        policy.setDescription(dto.getDescription());
        policy.setDaysBeforeCheckin(dto.getDaysBeforeCheckin());
        policy.setRefundPercentage(dto.getRefundPercentage());

        log.info("Updated cancellation policy id={} for hotelId={}", id, hotelId);
        return mapper.toResponseDto(repository.save(policy));
    }

    @Override
    public void delete(Long hotelId, Long id) {
        if (!hotelRepository.existsById(hotelId))
            throw new HotelNotFoundException(hotelId);

        CancellationPolicy policy = repository.findById(id)
                .orElseThrow(() -> new CancellationPolicyNotFoundException(id));

        if (!policy.getHotel().getId().equals(hotelId))
            throw new CancellationPolicyNotBelongToHotelException(id, hotelId);

        // safe to delete — bookings have their own snapshot so they are unaffected
        repository.delete(policy);
        log.info("Deleted cancellation policy id={} for hotelId={}", id, hotelId);
    }
}