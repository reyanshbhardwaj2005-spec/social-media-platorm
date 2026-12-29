package com.photoshare.notification_serivce.dto.request;

import com.photoshare.notification_serivce.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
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
    private UUID eventId;

    @NotNull
    private UUID recipientId;

    @NotNull
    private UUID actorId;

    @NotNull
    private NotificationType type;

    private UUID referenceId;

    @NotBlank
    private String message;
}