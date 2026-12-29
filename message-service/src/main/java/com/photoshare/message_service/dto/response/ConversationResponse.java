package com.photoshare.message_service.dto.response;

import com.photoshare.message_service.entitiy.Conversation;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Setter
@Getter
public class ConversationResponse {

    public ConversationResponse() {
    }

    public ConversationResponse(UUID id, UUID otherUserId, String status, UUID requestSenderId, LocalDateTime lastMessageAt, LocalDateTime createdAt) {
        this.id = id;
        this.otherUserId = otherUserId;
        this.status = status;
        this.requestSenderId = requestSenderId;
        this.lastMessageAt = lastMessageAt;
        this.createdAt = createdAt;
    }

    private UUID id;
    private UUID otherUserId;
    private String status;
    private UUID requestSenderId;
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;

    public static ConversationResponse from(Conversation c, UUID viewer) {

        UUID other = c.getUserOneId().equals(viewer)
                ? c.getUserTwoId()
                : c.getUserOneId();

        return new ConversationResponse(
                c.getId(),
                other,
                c.getStatus().name(),
                c.getRequestSenderId(),
                c.getLastMessageAt(),
                c.getCreatedAt()
        );
    }
}
