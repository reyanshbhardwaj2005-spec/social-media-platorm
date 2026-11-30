package com.photoshare.social_serivce.client;

import com.photoshare.social_serivce.dto.request.NotificationEventRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class NotificationServiceRestClient {

    private final RestClient client;
    private final String eventPath;
    private final String internalToken;

    public NotificationServiceRestClient(
            @Qualifier("notificationRestClient") RestClient client,
            @Value("${app.clients.notification-event-path}") String eventPath,
            @Value("${app.clients.notification-service-token}") String internalToken) {
        this.client = client;
        this.eventPath = eventPath;
        this.internalToken = internalToken;
    }

    public void sendEvent(NotificationEventRequest event) {
        client.post()
                .uri(eventPath)
                .header("X-INTERNAL-SERVICE-TOKEN", internalToken)
                .header(HttpHeaders.CONTENT_TYPE, "application/json")
                .body(event)
                .retrieve()
                .toBodilessEntity();
    }
}
