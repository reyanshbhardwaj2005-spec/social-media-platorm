package com.photoshare.notification_serivce.dto.response;

import com.photoshare.notification_serivce.entity.Notification;
import com.photoshare.notification_serivce.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class NotificationResponse {

    public UUID id;
    public UUID actorId;
    public NotificationType type;
    public UUID referenceId;
    public String message;
    public boolean read;
    public LocalDateTime createdAt;

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(),
                n.getActorId(),
                n.getType(),
                n.getReferenceId(),
                n.getMessage(),
                n.isRead(),
                n.getCreatedAt());
    }

}
