package org.example.rest.notification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository extends JpaRepository<AppNotification, Long>, JpaSpecificationExecutor<AppNotification> {

    Page<AppNotification> findByRecipientId(Long recipientId, Pageable pageable);

    Optional<AppNotification> findByIdAndRecipientId(Long id, Long recipientId);

    long countByRecipientIdAndIsRead(Long recipientId, Boolean isRead);

    Page<AppNotification> findByStatus(NotificationStatus status, Pageable pageable);

    List<AppNotification> findByStatusIn(List<NotificationStatus> statuses);

    @Modifying
    @Query("UPDATE AppNotification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.recipient.id = :userId AND n.isRead = false")
    int markAllAsRead(@Param("userId") Long userId);
}