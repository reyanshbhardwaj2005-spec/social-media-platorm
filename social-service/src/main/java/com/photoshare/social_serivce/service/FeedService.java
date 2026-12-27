package com.photoshare.social_serivce.service;

import com.photoshare.social_serivce.client.PostServiceRestClient;
import com.photoshare.social_serivce.entity.Follow;
import com.photoshare.social_serivce.enums.FollowStatus;
import com.photoshare.social_serivce.repository.FollowRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FeedService {

    private final FollowRepository followRepository;
    private final PostServiceRestClient postServiceClient;

    public FeedService(FollowRepository followRepository, PostServiceRestClient postServiceClient) {
        this.followRepository = followRepository;
        this.postServiceClient = postServiceClient;
    }

    public Map<String, Object> getFeed(UUID viewerId, int page, int size, String accessToken) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Invalid pagination values.");

        // Home feed: own posts plus posts from accounts the viewer follows with ACCEPTED status.
        List<UUID> visibleOwnerIds = new ArrayList<>();
        visibleOwnerIds.add(viewerId);

        Page<Follow> relationships = followRepository.findAllByFollowerIdAndStatus(
                viewerId, FollowStatus.ACCEPTED, PageRequest.of(0, 10000));
        relationships.getContent().stream()
                .map(Follow::getFollowingId)
                .filter(id -> !visibleOwnerIds.contains(id))
                .forEach(visibleOwnerIds::add);

        return postServiceClient.getFeed(visibleOwnerIds, page, size, accessToken);
    }
}
