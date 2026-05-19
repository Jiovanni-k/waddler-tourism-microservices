package org.example.rest.notification;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.rest.security.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "Query notification history")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all notifications (admin only)")
    public Page<NotificationResponseDto> listAll(Pageable pageable) {
        return notificationService.listAll(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get notification by ID (admin only)")
    public ResponseEntity<NotificationResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.getById(id));
    }

    @GetMapping("/my")
    @Operation(summary = "List notifications for the authenticated user")
    public Page<NotificationResponseDto> myNotifications(Pageable pageable) {
        Long userId = SecurityUtil.getCurrentUserId();
        return notificationService.listByUserId(userId, pageable);
    }

    @GetMapping("/by-type")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List notifications filtered by type (admin only)")
    public Page<NotificationResponseDto> byType(@RequestParam NotificationType type, Pageable pageable) {
        return notificationService.listByType(type, pageable);
    }

    @GetMapping("/by-status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List notifications filtered by status (admin only)")
    public Page<NotificationResponseDto> byStatus(@RequestParam NotificationStatus status, Pageable pageable) {
        return notificationService.listByStatus(status, pageable);
    }
}
