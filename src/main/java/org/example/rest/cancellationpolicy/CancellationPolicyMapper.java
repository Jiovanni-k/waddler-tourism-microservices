package org.example.rest.cancellationpolicy;

import org.springframework.stereotype.Component;

@Component
public class CancellationPolicyMapper {

    public CancellationPolicy toEntity(CancellationPolicyRequestDto dto) {
        CancellationPolicy policy = new CancellationPolicy();
        policy.setName(dto.getName());
        policy.setDescription(dto.getDescription());
        policy.setDaysBeforeCheckin(dto.getDaysBeforeCheckin());
        policy.setRefundPercentage(dto.getRefundPercentage());
        return policy;
    }

    public CancellationPolicyResponseDto toResponseDto(CancellationPolicy policy) {
        CancellationPolicyResponseDto dto = new CancellationPolicyResponseDto();
        dto.setId(policy.getId());
        dto.setName(policy.getName());
        dto.setDisplayName(policy.getName().getDisplayName());
        dto.setDescription(policy.getDescription());
        dto.setDaysBeforeCheckin(policy.getDaysBeforeCheckin());
        dto.setRefundPercentage(policy.getRefundPercentage());
        dto.setCreatedAt(policy.getCreatedAt());
        dto.setUpdatedAt(policy.getUpdatedAt());
        return dto;
    }
}