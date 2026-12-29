package com.photoshare.message_service.client;

import com.photoshare.message_service.dto.request.NotificationEventRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

@Component
public class NotificationClient {

    private final RestClient client;
    private final String internalToken;

    public NotificationClient(@Qualifier("notificationRestClient") RestClient client,
                              @Value("${app.notification.internal-token}") String internalToken) {
        if (internalToken == null || internalToken.isBlank()) {
            throw new IllegalArgumentException("NOTIFICATION_SERVICE_TOKEN must be configured.");
        }
        this.client = client;
        this.internalToken = internalToken;
        System.out.println("===== NOTIFICATION CLIENT =====");
        System.out.println("Notification URL: " +
                client.toString());
        System.out.println("Internal token configured: " +
                (internalToken != null && !internalToken.isBlank()));
        System.out.println("Internal token length: " +
                internalToken.getBytes(StandardCharsets.UTF_8).length);
    }

    public void sendMessageNotification(NotificationEventRequest event) {
        client.post()
                .uri("/internal/notifications/events")
                .header("X-INTERNAL-SERVICE-TOKEN", internalToken)
                .contentType(MediaType.APPLICATION_JSON)
                .body(event)
                .retrieve()
                .toBodilessEntity();
    }
}
