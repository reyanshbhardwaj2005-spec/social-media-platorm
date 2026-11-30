package com.photoshare.social_serivce.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

// Mirrors the existing Post Service PostResponse contract.
public record PostOwnerResponse(
        UUID id,
        UUID userId,
        UUID mediaId,
        String imageUrl,
        String caption,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
