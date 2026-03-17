package org.example.rest.contact;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.rest.PagedResponse;
import org.example.rest.security.SecurityUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/contact")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService service;

    // ── PUBLIC: anyone can submit ─────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<ContactResponseDto.UserView> submit(
            @Valid @RequestBody ContactRequestDto dto
    ) {
        Long userId = SecurityUtil.getCurrentUserId();
        return ResponseEntity.status(HttpStatus.CREATED).body(service.submit(dto, userId));
    }

    // ── USER: view own submissions ────────────────────────────────────────────

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ContactResponseDto.UserView>> getMyRequests() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.ok(service.getByUserId(userId));
    }

    // ── ADMIN only ────────────────────────────────────────────────────────────

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PagedResponse<ContactResponseDto.AdminView>> list(
            @RequestParam(required = false) ContactStatus status,
            @RequestParam(required = false) ContactPriority priority,
            @RequestParam(required = false) ContactCategory category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(service.list(status, priority, category, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContactResponseDto.AdminView> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContactResponseDto.AdminView> update(
            @PathVariable Long id,
            @RequestBody ContactUpdateRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ContactResponseDto.AdminView> resolve(
            @PathVariable Long id,
            @Valid @RequestBody ContactResolveRequest request
    ) {
        Long adminId = SecurityUtil.getCurrentUserId();
        if (adminId == null) throw new IllegalArgumentException("Not authenticated");
        return ResponseEntity.ok(service.resolve(id, request, adminId));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}