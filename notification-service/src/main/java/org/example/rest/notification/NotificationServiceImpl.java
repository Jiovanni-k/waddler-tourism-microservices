package org.example.rest.notification;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationServiceImpl.class);

    private final NotificationRepository repository;

    @Override
    public NotificationResponseDto getById(Long id) {
        return repository.findById(id)
                .map(NotificationResponseDto::from)
                .orElseThrow(() -> new NotificationNotFoundException(id));
    }

    @Override
    public Page<NotificationResponseDto> listAll(Pageable pageable) {
        return repository.findAll(pageable).map(NotificationResponseDto::from);
    }

    @Override
    public Page<NotificationResponseDto> listByUserId(Long userId, Pageable pageable) {
        return repository.findByUserId(userId, pageable).map(NotificationResponseDto::from);
    }

    @Override
    public Page<NotificationResponseDto> listByType(NotificationType type, Pageable pageable) {
        return repository.findByType(type, pageable).map(NotificationResponseDto::from);
    }

    @Override
    public Page<NotificationResponseDto> listByStatus(NotificationStatus status, Pageable pageable) {
        return repository.findByStatus(status, pageable).map(NotificationResponseDto::from);
    }

    @Override
    @Transactional
    public Notification saveIfNew(Notification notification) {
        if (repository.existsByMessageId(notification.getMessageId())) {
            log.warn("Duplicate message ignored: messageId={} type={}", notification.getMessageId(), notification.getType());
            return null;
        }
        Notification saved = repository.save(notification);
        log.info("Notification saved id={} type={} status={}", saved.getId(), saved.getType(), saved.getStatus());
        return saved;
    }
}
