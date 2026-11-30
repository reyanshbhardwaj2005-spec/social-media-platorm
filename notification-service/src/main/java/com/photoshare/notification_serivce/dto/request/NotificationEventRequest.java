package com.photoshare.notification_serivce.dto.request;

import com.photoshare.notification_serivce.enums.NotificationType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEventRequest {

    @NotNull
    public UUID eventId;

    @NotNull
    public UUID recipientId;

    @NotNull
    public UUID actorId;

    @NotNull
    public NotificationType type;

    public UUID referenceId;
}
