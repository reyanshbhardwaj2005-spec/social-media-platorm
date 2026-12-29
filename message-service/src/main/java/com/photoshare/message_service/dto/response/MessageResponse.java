package com.photoshare.message_service.dto.response;

import com.photoshare.message_service.entitiy.ChatMessage;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
public class MessageResponse {

    public MessageResponse() {
    }

    public MessageResponse(UUID id, UUID conversationId, UUID senderId, String content, String type, LocalDateTime createdAt, LocalDateTime readAt) {
        this.id = id;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.type = type;
        this.createdAt = createdAt;
        this.readAt = readAt;
    }

    private UUID id;
    private UUID conversationId;
    private UUID senderId;
    private String content;
    private String type;
    private LocalDateTime createdAt;
    private LocalDateTime readAt;

    public static MessageResponse from(ChatMessage m) {
        return new MessageResponse(
                m.getId(),
                m.getConversationId(),
                m.getSenderId(),
                m.getContent(),
                m.getMessageType().name(),
                m.getCreatedAt(),
                m.getReadAt()
        );
    }
}
