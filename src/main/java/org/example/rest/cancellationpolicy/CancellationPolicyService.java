package org.example.rest.cancellationpolicy;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface CancellationPolicyService {

    CancellationPolicyResponseDto create(CancellationPolicyRequestDto dto);

    CancellationPolicyResponseDto getById(Long id);

    Page<CancellationPolicyResponseDto> getAll(
            CancellationPolicyName name,
            Integer minDays,
            Integer maxDays,
            BigDecimal minRefund,
            BigDecimal maxRefund,
            String keyword,
            Pageable pageable
    );

    CancellationPolicyResponseDto update(Long id, CancellationPolicyRequestDto dto);

    void delete(Long id);

    // calculates the refund amount based on how many days before check-in the cancellation happens
    BigDecimal calculateRefund(Long policyId, BigDecimal totalAmount, int daysBeforeCheckin);
}