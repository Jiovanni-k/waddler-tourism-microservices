package org.example.rest.cancellationpolicy;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/cancellation-policies")
@RequiredArgsConstructor
@Validated
public class CancellationPolicyController {

    private final CancellationPolicyService service;

    @PostMapping
    public ResponseEntity<CancellationPolicyResponseDto> create(
            @Valid @RequestBody CancellationPolicyRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CancellationPolicyResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<CancellationPolicyResponseDto>> getAll(
            @RequestParam(required = false) CancellationPolicyName name,
            @RequestParam(required = false) Integer minDays,
            @RequestParam(required = false) Integer maxDays,
            @RequestParam(required = false) BigDecimal minRefund,
            @RequestParam(required = false) BigDecimal maxRefund,
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.getAll(name, minDays, maxDays, minRefund, maxRefund, keyword, pageable));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CancellationPolicyResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody CancellationPolicyRequestDto dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // endpoint to calculate refund for a booking cancellation
    // e.g. POST /cancellation-policies/1/calculate-refund?totalAmount=500&daysBeforeCheckin=3
    @PostMapping("/{id}/calculate-refund")
    public ResponseEntity<BigDecimal> calculateRefund(
            @PathVariable Long id,
            @RequestParam BigDecimal totalAmount,
            @RequestParam int daysBeforeCheckin) {
        return ResponseEntity.ok(service.calculateRefund(id, totalAmount, daysBeforeCheckin));
    }
}