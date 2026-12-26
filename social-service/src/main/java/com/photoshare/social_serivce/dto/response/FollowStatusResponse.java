package com.photoshare.social_serivce.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FollowStatusResponse {
    private UUID userId;

    // True only when the current user is an ACCEPTED follower of userId.
    private boolean following;

    // True only when userId is an ACCEPTED follower of the current user.
    private boolean followedByMe;

    // True when the current user has sent a PENDING request to userId.
    private boolean followRequestPending;

    private long followerCount;
    private long followingCount;
}
