package com.photoshare.message_service.repository;

import com.photoshare.message_service.entitiy.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

    Optional<Conversation> findByIdAndUserOneIdOrIdAndUserTwoId(UUID id1, UUID userOne, UUID id2, UUID userTwo);
    List<Conversation> findByUserOneIdOrUserTwoIdOrderByLastMessageAtDesc(UUID userOne, UUID userTwo);
    Optional<Conversation> findByUserOneIdAndUserTwoId(UUID one, UUID two);
}
