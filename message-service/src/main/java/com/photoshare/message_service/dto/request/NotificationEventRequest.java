package com.photoshare.message_service.dto.request;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class NotificationEventRequest {

    private UUID eventId;

    private UUID recipientId;

    private UUID actorId;

    private String type;

    private UUID referenceId;

    private String message;
}