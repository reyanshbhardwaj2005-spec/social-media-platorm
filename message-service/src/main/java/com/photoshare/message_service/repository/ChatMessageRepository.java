package com.photoshare.message_service.repository;

import com.photoshare.message_service.entitiy.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    Page<ChatMessage> findByConversationIdOrderByCreatedAtDesc(UUID conversationId, Pageable pageable);
    long countByConversationIdAndSenderIdNotAndReadAtIsNull(UUID conversationId, UUID userId);

}
