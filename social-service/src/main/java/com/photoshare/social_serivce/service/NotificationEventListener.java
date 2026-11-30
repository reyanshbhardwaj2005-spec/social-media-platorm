package com.photoshare.social_serivce.service;

import com.photoshare.social_serivce.client.NotificationServiceRestClient;
import com.photoshare.social_serivce.dto.request.NotificationEventRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final NotificationServiceRestClient notificationClient;

    public NotificationEventListener(NotificationServiceRestClient notificationClient) {
        this.notificationClient = notificationClient;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificationEvent(NotificationEventRequest event) {
        try {
            notificationClient.sendEvent(event);
        } catch (RuntimeException ex) {
            // Social action has already committed; never turn a successful like/follow/comment into a failure.
            log.error("Failed to send notification event {} to Notification Service", event.eventId(), ex);
        }
    }
}
