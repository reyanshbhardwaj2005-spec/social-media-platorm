package com.photoshare.message_service.service;

import com.photoshare.message_service.client.NotificationClient;
import com.photoshare.message_service.dto.request.NotificationEventRequest;
import com.photoshare.message_service.dto.response.ConversationResponse;
import com.photoshare.message_service.dto.response.MessageResponse;
import com.photoshare.message_service.entitiy.ChatMessage;
import com.photoshare.message_service.entitiy.Conversation;
import com.photoshare.message_service.enums.ConversationStatus;
import com.photoshare.message_service.repository.ChatMessageRepository;
import com.photoshare.message_service.repository.ConversationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class MessageService {

    private final ConversationRepository conversations;
    private final ChatMessageRepository messages;
    private final NotificationClient notificationClient;
    private final SimpMessagingTemplate messaging;
    private final int maxLength;

    public MessageService(ConversationRepository conversations, ChatMessageRepository messages,
                          NotificationClient notificationClient, SimpMessagingTemplate messaging,
                          @Value("${app.messaging.max-message-length:2000}") int maxLength) {
        this.conversations = conversations;
        this.messages = messages;
        this.notificationClient = notificationClient;
        this.messaging = messaging;
        this.maxLength = maxLength;
    }

    @Transactional
    public ConversationResponse createConversation(UUID currentUser, UUID recipient) {
        if (currentUser.equals(recipient)) throw new IllegalArgumentException("You cannot message yourself.");
        UUID one = currentUser.compareTo(recipient) < 0 ? currentUser : recipient;
        UUID two = currentUser.compareTo(recipient) < 0 ? recipient : currentUser;
        Conversation c = conversations.findByUserOneIdAndUserTwoId(one, two).orElseGet(() -> {
            Conversation created = new Conversation();
            created.setUserOneId(one);
            created.setUserTwoId(two);
            created.setRequestSenderId(currentUser);
            created.setStatus(ConversationStatus.REQUEST_PENDING);
            return conversations.save(created);
        });
        return ConversationResponse.from(c, currentUser);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> listConversations(UUID userId, boolean requestsOnly) {
        return conversations.findByUserOneIdOrUserTwoIdOrderByLastMessageAtDesc(userId, userId).stream()
                .filter(c -> requestsOnly
                        ? c.getStatus() == ConversationStatus.REQUEST_PENDING && !c.getRequestSenderId().equals(userId)
                        : c.getStatus() == ConversationStatus.ACCEPTED)
                .map(c -> ConversationResponse.from(c, userId)).toList();
    }

    @Transactional
    public ConversationResponse acceptRequest(UUID userId, UUID conversationId) {
        Conversation c = getConversation(conversationId, userId);
        if (c.getStatus() != ConversationStatus.REQUEST_PENDING)
            throw new IllegalStateException("This message request is no longer pending.");
        if (c.getRequestSenderId().equals(userId))
            throw new IllegalStateException("You cannot accept your own message request.");
        c.setStatus(ConversationStatus.ACCEPTED);
        return ConversationResponse.from(c, userId);
    }

    @Transactional
    public void rejectRequest(UUID userId, UUID conversationId) {
        Conversation c = getConversation(conversationId, userId);
        if (c.getStatus() != ConversationStatus.REQUEST_PENDING || c.getRequestSenderId().equals(userId))
            throw new IllegalStateException("You cannot reject this request.");
        c.setStatus(ConversationStatus.REJECTED);
    }

    @Transactional
    public MessageResponse send(UUID senderId, UUID conversationId, String content) {
        if (content == null || content.isBlank() || content.length() > maxLength)
            throw new IllegalArgumentException("Message must contain 1 to " + maxLength + " characters.");
        Conversation c = getConversation(conversationId, senderId);
        if (c.getStatus() == ConversationStatus.REJECTED)
            throw new IllegalStateException("This message request was rejected.");
        if (c.getStatus() == ConversationStatus.REQUEST_PENDING && !c.getRequestSenderId().equals(senderId))
            throw new IllegalStateException("Accept the message request before replying.");

        ChatMessage m = new ChatMessage();
        m.setConversationId(conversationId);
        m.setSenderId(senderId);
        m.setContent(content.trim());
        ChatMessage saved = messages.save(m);
        c.setLastMessageAt(saved.getCreatedAt());

        UUID recipient = c.getUserOneId().equals(senderId) ? c.getUserTwoId() : c.getUserOneId();
        MessageResponse response = MessageResponse.from(saved);
        messaging.convertAndSendToUser(recipient.toString(), "/queue/messages", response);
        messaging.convertAndSendToUser(senderId.toString(), "/queue/messages", response);

        // The event ID is the message ID, so Notification Service's unique event_id prevents duplicate pushes.
        notificationClient.sendMessageNotification(
                new NotificationEventRequest(
                        saved.getId(),
                        recipient,
                        senderId,
                        "NEW_MESSAGE",
                        conversationId,
                        saved.getContent()));
        return response;
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> history(UUID userId, UUID conversationId, int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid pagination values.");
        getConversation(conversationId, userId);
        Conversation c = getConversation(conversationId, userId);
        if (c.getStatus() != ConversationStatus.ACCEPTED &&
                !c.getRequestSenderId().equals(userId))
            throw new IllegalStateException("Accept the message request to view this conversation.");
        return messages.findByConversationIdOrderByCreatedAtDesc(conversationId, PageRequest.of(page, size))
                .map(MessageResponse::from);
    }

    @Transactional
    public void markConversationRead(UUID userId, UUID conversationId) {
        Conversation c = getConversation(conversationId, userId);
        if (c.getStatus() != ConversationStatus.ACCEPTED)
            throw new IllegalStateException("Only accepted conversations can be marked read.");
        Page<ChatMessage> unread = messages.findByConversationIdOrderByCreatedAtDesc(
                conversationId, PageRequest.of(0, 100));
        LocalDateTime now = LocalDateTime.now();
        unread.getContent().stream().filter(m -> !m.getSenderId().equals(userId) && m.getReadAt() == null)
                .forEach(m -> m.setReadAt(now));
    }

    @Transactional
    public void deleteOwnMessage(UUID userId, UUID messageId) {
        ChatMessage m = messages.findById(messageId)
                .orElseThrow(() -> new NoSuchElementException("Message not found."));
        getConversation(m.getConversationId(), userId);
        if (!m.getSenderId().equals(userId)) throw new SecurityException("You can delete only your own messages.");
        messages.delete(m);
    }

    private Conversation getConversation(UUID id, UUID userId) {
        return conversations.findById(id).filter(c ->
                        c.getUserOneId().equals(userId) || c.getUserTwoId().equals(userId))
                .orElseThrow(() -> new NoSuchElementException("Conversation not found."));
    }
}
