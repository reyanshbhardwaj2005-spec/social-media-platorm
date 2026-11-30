package com.photoshare.notification_serivce.service;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.MessagingErrorCode;
import com.photoshare.notification_serivce.entity.DeviceToken;
import com.photoshare.notification_serivce.repository.DeviceTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PushNotificationService {

    private static final Logger log = LoggerFactory.getLogger(PushNotificationService.class);

    private final DeviceTokenRepository deviceTokenRepository;
    private final boolean firebaseEnabled;

    public PushNotificationService(
            DeviceTokenRepository deviceTokenRepository,
            @Value("${app.firebase.enabled:true}") boolean firebaseEnabled) {
        this.deviceTokenRepository = deviceTokenRepository;
        this.firebaseEnabled = firebaseEnabled;
    }

    public void send(DeviceToken device, String title, String body,
                     String type, String referenceId, String notificationId) {

        if (!firebaseEnabled) {
            log.info("Firebase push disabled; persisted notification {} for user {}",
                    notificationId, device.getUserId());
            return;
        }

        try {
            Message message = Message.builder()
                    .setToken(device.getFcmToken())
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(title).setBody(body).build())
                    .putData("type", type)
                    .putData("referenceId", referenceId == null ? "" : referenceId)
                    .putData("notificationId", notificationId)
                    .build();

            FirebaseMessaging.getInstance().send(message);
        } catch (FirebaseMessagingException ex) {
            MessagingErrorCode code = ex.getMessagingErrorCode();
            if (code == MessagingErrorCode.UNREGISTERED) {
                device.setActive(false);
                deviceTokenRepository.save(device);
                log.info("Disabled unregistered FCM token for user {}", device.getUserId());
                return;
            }
            log.error("FCM push failed for notification {}: {}", notificationId, ex.getMessage());
            throw new IllegalStateException("FCM send failed.", ex);
        }
    }
}
