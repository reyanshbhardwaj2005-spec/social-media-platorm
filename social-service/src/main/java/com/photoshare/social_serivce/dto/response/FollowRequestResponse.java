package com.photoshare.social_serivce.dto.response;

import com.photoshare.social_serivce.enums.FollowStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowRequestResponse {
    private UUID id;
    private UUID followerId;
    private UUID followingId;
    private FollowStatus status;
    private LocalDateTime createdAt;
}
