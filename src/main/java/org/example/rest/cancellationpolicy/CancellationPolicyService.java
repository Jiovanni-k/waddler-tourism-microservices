package org.example.rest.cancellationpolicy;

import org.example.rest.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface CancellationPolicyService {

    CancellationPolicyResponseDto create(Long hotelId, CancellationPolicyRequestDto dto);

    CancellationPolicyResponseDto getById(Long hotelId, Long id);

    // list all policies for a hotel with optional filters
    PagedResponse<CancellationPolicyResponseDto> list(
            Long hotelId,
            CancellationPolicyName name,
            Integer minDays,
            Integer maxDays,
            BigDecimal minRefund,
            BigDecimal maxRefund,
            Pageable pageable
    );

    CancellationPolicyResponseDto update(Long hotelId, Long id, CancellationPolicyRequestDto dto);

    void delete(Long hotelId, Long id);
}