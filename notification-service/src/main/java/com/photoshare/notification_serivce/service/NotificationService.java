package com.photoshare.notification_serivce.service;

import com.photoshare.notification_serivce.dto.request.NotificationEventRequest;
import com.photoshare.notification_serivce.entity.DeviceToken;
import com.photoshare.notification_serivce.entity.Notification;
import com.photoshare.notification_serivce.enums.NotificationType;
import com.photoshare.notification_serivce.repository.DeviceTokenRepository;
import com.photoshare.notification_serivce.repository.NotificationRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notifications;
    private final PushNotificationService push;
    private final DeviceTokenRepository device;

    public NotificationService(NotificationRepository notifications,
                               PushNotificationService push,
                               DeviceTokenRepository device) {
        this.notifications = notifications;
        this.push = push;
        this.device = device;
    }

    @Transactional
    public void createAndPush(@Valid NotificationEventRequest event) {
        if (event.getRecipientId().equals(event.getActorId())) {
            return;
        }

        if (notifications.existsByEventId(event.getEventId())) {
            return;
        }

        Notification notification = new Notification();
        notification.setEventId(event.getEventId());
        notification.setRecipientId(event.getRecipientId());
        notification.setActorId(event.getActorId());
        notification.setType(event.getType());
        notification.setReferenceId(event.getReferenceId());
        notification.setMessage(messageFor(event));
        notification.setRead(false);

        Notification saved = notifications.saveAndFlush(notification);
        List<DeviceToken> activeTokens =
                device.findAllByUserIdAndActiveTrue(event.getRecipientId());

        String title = titleFor(event.getType());
        String body = saved.getMessage();
        String referenceId = event.getReferenceId() == null
                ? null : event.getReferenceId().toString();
        String notificationId = saved.getId().toString();

        // Push delivery runs only after the notification transaction commits.
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                for (DeviceToken token : activeTokens) {
                    try {
                        push.send(token, title, body, event.getType().name(),
                                referenceId, notificationId);
                    } catch (RuntimeException ex) {
                        // The notification remains persisted. Add an outbox/retry worker for production.
                        log.error("Could not deliver notification {} to device {}",
                                notificationId, token.getId(), ex);
                    }
                }
            }
        });
    }

    @Transactional(readOnly = true)
    public Page<Notification> list(UUID userId, int page, int size) {
        validatePage(page, size);
        return notifications.findAllByRecipientIdOrderByCreatedAtDesc(
                userId, PageRequest.of(page, size));
    }

    @Transactional(readOnly = true)
    public Long unreadCount(UUID userId) {
        return notifications.countByRecipientIdAndReadFalse(userId);
    }

    @Transactional
    public void markRead(UUID userId, UUID notificationId) {
        Notification notification = notifications.findByIdAndRecipientId(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found."));
        notification.setRead(true);
    }

    @Transactional
    public void markAllRead(UUID userId) {
        notifications.markAllReadByRecipientId(userId);
    }

    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination values.");
        }
    }

    private String titleFor(NotificationType type) {

        return switch (type) {

            case NEW_FOLLOWER -> "New follower";

            case POST_LIKED -> "New like";

            case NEW_COMMENT -> "New comment";

            case NEW_MESSAGE -> "New message";
        };
    }

    private String messageFor(NotificationEventRequest event) {

        return switch (event.getType()) {

            case NEW_FOLLOWER ->
                    "Someone started following you.";

            case POST_LIKED ->
                    "Someone liked your post.";

            case NEW_COMMENT ->
                    "Someone commented on your post.";

            case NEW_MESSAGE ->
                    event.getMessage();
        };
    }
}
