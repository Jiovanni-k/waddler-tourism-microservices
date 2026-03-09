package org.example.rest.cancellationpolicy;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class CancellationPolicyServiceImpl implements CancellationPolicyService {

    private final CancellationPolicyRepository repository;
    private final CancellationPolicyMapper mapper;

    @Override
    public CancellationPolicyResponseDto create(CancellationPolicyRequestDto dto) {
        // prevent duplicate policy names
        if (repository.findByName(dto.getName()).isPresent()) {
            throw new CancellationNotAllowedException(
                    "A cancellation policy with name '" + dto.getName().getDisplayName() + "' already exists"
            );
        }
        CancellationPolicy policy = mapper.toEntity(dto);
        return mapper.toResponseDto(repository.save(policy));
    }

    @Override
    public CancellationPolicyResponseDto getById(Long id) {
        CancellationPolicy policy = repository.findById(id)
                .orElseThrow(() -> new CancellationPolicyNotFoundException(id));
        return mapper.toResponseDto(policy);
    }

    @Override
    public Page<CancellationPolicyResponseDto> getAll(
            CancellationPolicyName name,
            Integer minDays,
            Integer maxDays,
            BigDecimal minRefund,
            BigDecimal maxRefund,
            String keyword,
            Pageable pageable) {

        Specification<CancellationPolicy> spec = Specification
                .where(CancellationPolicySpecification.hasName(name))
                .and(CancellationPolicySpecification.minDaysBeforeCheckin(minDays))
                .and(CancellationPolicySpecification.maxDaysBeforeCheckin(maxDays))
                .and(CancellationPolicySpecification.minRefundPercentage(minRefund))
                .and(CancellationPolicySpecification.maxRefundPercentage(maxRefund))
                .and(CancellationPolicySpecification.descriptionContains(keyword));

        return repository.findAll(spec, pageable).map(mapper::toResponseDto);
    }

    @Override
    public CancellationPolicyResponseDto update(Long id, CancellationPolicyRequestDto dto) {
        CancellationPolicy policy = repository.findById(id)
                .orElseThrow(() -> new CancellationPolicyNotFoundException(id));

        // if the name is being changed, make sure the new name is not already taken
        if (!policy.getName().equals(dto.getName()) && repository.findByName(dto.getName()).isPresent()) {
            throw new CancellationNotAllowedException(
                    "A cancellation policy with name '" + dto.getName().getDisplayName() + "' already exists"
            );
        }

        policy.setName(dto.getName());
        policy.setDescription(dto.getDescription());
        policy.setDaysBeforeCheckin(dto.getDaysBeforeCheckin());
        policy.setRefundPercentage(dto.getRefundPercentage());

        return mapper.toResponseDto(repository.save(policy));
    }

    @Override
    public void delete(Long id) {
        CancellationPolicy policy = repository.findById(id)
                .orElseThrow(() -> new CancellationPolicyNotFoundException(id));

        if (!policy.getBookings().isEmpty()) {
            throw new CancellationNotAllowedException(
                    "Cannot delete a cancellation policy that is attached to one or more bookings"
            );
        }

        repository.deleteById(id);
    }

    @Override
    public BigDecimal calculateRefund(Long policyId, BigDecimal totalAmount, int daysBeforeCheckin) {
        CancellationPolicy policy = repository.findById(policyId)
                .orElseThrow(() -> new CancellationPolicyNotFoundException(policyId));

        // if cancellation happens before the required days, full refund percentage applies
        // if cancellation happens after the required days (too late), no refund
        if (daysBeforeCheckin >= policy.getDaysBeforeCheckin()) {
            return totalAmount
                    .multiply(policy.getRefundPercentage())
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            throw new CancellationNotAllowedException(
                    "Cancellation is not allowed. This policy requires cancellation at least "
                            + policy.getDaysBeforeCheckin() + " day(s) before check-in. "
                            + "You are trying to cancel only " + daysBeforeCheckin + " day(s) before check-in."
            );
        }
    }
}