package com.photoshare.message_service.controller;

import com.photoshare.message_service.dto.request.CreateConversationRequest;
import com.photoshare.message_service.dto.request.SendMessageRequest;
import com.photoshare.message_service.dto.response.ConversationResponse;
import com.photoshare.message_service.dto.response.MessageResponse;
import com.photoshare.message_service.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/message")
public class MessageController {

    private final MessageService service;

    public MessageController(MessageService service) {
        this.service = service;
    }

    @PostMapping("/conversations")
    public ConversationResponse create(@AuthenticationPrincipal Jwt jwt,
                                       @Valid @RequestBody CreateConversationRequest request) {
        return service.createConversation(userId(jwt), request.getRecipientId());
    }

    @GetMapping("/conversations")
    public List<ConversationResponse> conversations(@AuthenticationPrincipal Jwt jwt,
                                                    @RequestParam(defaultValue = "false") boolean requests) {
        return service.listConversations(userId(jwt), requests);
    }

    @PostMapping("/conversations/{id}/accept")
    public ConversationResponse accept(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.acceptRequest(userId(jwt), id);
    }

    @PostMapping("/conversations/{id}/reject")
    public ResponseEntity<Void> reject(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.rejectRequest(userId(jwt), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/conversations/{id}")
    public Page<MessageResponse> history(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "30") int size) {
        return service.history(userId(jwt), id, page, size);
    }

    @PostMapping("/conversations/{id}")
    public MessageResponse send(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id,
                                @Valid @RequestBody SendMessageRequest request) {
        return service.send(userId(jwt), id, request.getContent());
    }

    @PostMapping("/conversations/{id}/read")
    public ResponseEntity<Void> markRead(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        service.markConversationRead(userId(jwt), id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID messageId) {
        service.deleteOwnMessage(userId(jwt), messageId);
        return ResponseEntity.noContent().build();
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
