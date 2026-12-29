package com.photoshare.message_service.dto.request;

import lombok.*;

import java.util.UUID;

@Data
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CreateConversationRequest {

    private UUID recipientId;
}
