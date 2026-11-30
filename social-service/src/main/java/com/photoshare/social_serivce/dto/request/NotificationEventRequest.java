package com.photoshare.social_serivce.dto.request;

import com.photoshare.social_serivce.enums.NotificationType;

import java.util.UUID;

public record NotificationEventRequest(
        UUID eventId,
        UUID recipientId,
        UUID actorId,
        NotificationType type,
        UUID referenceId
) {
}
