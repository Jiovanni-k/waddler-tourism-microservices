package org.example.rest.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    NotificationResponseDto getById(Long id);

    Page<NotificationResponseDto> listAll(Pageable pageable);

    Page<NotificationResponseDto> listByUserId(Long userId, Pageable pageable);

    Page<NotificationResponseDto> listByType(NotificationType type, Pageable pageable);

    Page<NotificationResponseDto> listByStatus(NotificationStatus status, Pageable pageable);

    /** Saves a notification record. Returns null if messageId is a duplicate (idempotency). */
    Notification saveIfNew(Notification notification);
}
