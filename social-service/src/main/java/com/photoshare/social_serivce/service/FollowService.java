package com.photoshare.social_serivce.service;

import com.photoshare.social_serivce.client.UserServiceRestClient;
import com.photoshare.social_serivce.dto.request.NotificationEventRequest;
import com.photoshare.social_serivce.dto.response.CountResponse;
import com.photoshare.social_serivce.dto.response.FollowResponse;
import com.photoshare.social_serivce.dto.response.FollowStatusResponse;
import com.photoshare.social_serivce.dto.response.PageResponse;
import com.photoshare.social_serivce.entity.Follow;
import com.photoshare.social_serivce.enums.FollowStatus;
import com.photoshare.social_serivce.enums.NotificationType;
import com.photoshare.social_serivce.exception.ResourceNotFoundException;
import com.photoshare.social_serivce.repository.FollowRepository;
import jakarta.ws.rs.BadRequestException;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class FollowService {

    private final FollowRepository repository;
    private final UserServiceRestClient userServiceClient;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    public FollowService(
            FollowRepository repository,
            UserServiceRestClient userServiceClient,
            org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.userServiceClient = userServiceClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public FollowResponse follow(UUID me, UUID target) {
        if (me.equals(target)) {
            throw new BadRequestException("You cannot follow yourself.");
        }

        userServiceClient.requireUser(target);

        if (repository.existsByFollowerIdAndFollowingId(me, target)) {
            throw new BadRequestException("A follow relationship or request already exists.");
        }

        FollowStatus status = userServiceClient.isPrivateAccount(target)
                ? FollowStatus.PENDING
                : FollowStatus.ACCEPTED;

        Follow follow = repository.save(new Follow(me, target, status));

        // Notify only when the relationship becomes an accepted follow.
        if (status == FollowStatus.ACCEPTED) {
            publishNewFollowerEvent(follow);
        }

        return toResponse(follow);
    }

    @Transactional
    public FollowResponse acceptRequest(UUID ownerId, UUID followerId) {
        Follow follow = repository
                .findByFollowerIdAndFollowingIdAndStatus(followerId, ownerId, FollowStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Pending follow request not found."));

        follow.setStatus(FollowStatus.ACCEPTED);
        Follow saved = repository.save(follow);
        publishNewFollowerEvent(saved);
        return toResponse(saved);
    }

    @Transactional
    public void rejectRequest(UUID ownerId, UUID followerId) {
        Follow follow = repository
                .findByFollowerIdAndFollowingIdAndStatus(followerId, ownerId, FollowStatus.PENDING)
                .orElseThrow(() -> new ResourceNotFoundException("Pending follow request not found."));
        repository.delete(follow);
    }

    public PageResponse<FollowResponse> pendingRequests(UUID ownerId, int page, int size) {
        return PageResponse.from(
                repository.findAllByFollowingIdAndStatus(
                        ownerId, FollowStatus.PENDING, pageable(page, size)
                ).map(this::toResponse)
        );
    }

    @Transactional
    public void unfollow(UUID me, UUID target) {
        Follow follow = repository.findByFollowerIdAndFollowingId(me, target)
                .orElseThrow(() -> new ResourceNotFoundException("Follow relationship or request not found."));
        repository.delete(follow);
    }

    public PageResponse<FollowResponse> followers(UUID userId, int page, int size) {
        return PageResponse.from(
                repository.findAllByFollowingIdAndStatus(
                        userId, FollowStatus.ACCEPTED, pageable(page, size)
                ).map(this::toResponse)
        );
    }

    public PageResponse<FollowResponse> following(UUID userId, int page, int size) {
        return PageResponse.from(repository.findAllByFollowerIdAndStatus(userId, FollowStatus.ACCEPTED, pageable(page, size)).map(this::toResponse));
    }

    public FollowStatusResponse status(UUID me, UUID target) {
        boolean following = repository.existsByFollowerIdAndFollowingIdAndStatus(
                me, target, FollowStatus.ACCEPTED
        );
        boolean followedByMe = repository.existsByFollowerIdAndFollowingIdAndStatus(
                target, me, FollowStatus.ACCEPTED
        );
        boolean pending = repository.existsByFollowerIdAndFollowingIdAndStatus(
                me, target, FollowStatus.PENDING
        );

        return new FollowStatusResponse(
                target,
                following,
                followedByMe,
                pending,
                repository.countByFollowingIdAndStatus(target, FollowStatus.ACCEPTED),
                repository.countByFollowerIdAndStatus(target, FollowStatus.ACCEPTED)
        );
    }

    public CountResponse followerCount(UUID userId) {
        return new CountResponse(repository.countByFollowingIdAndStatus(userId, FollowStatus.ACCEPTED));
    }

    public CountResponse followingCount(UUID userId) {
        return new CountResponse(repository.countByFollowerIdAndStatus(userId, FollowStatus.ACCEPTED));
    }

    private Pageable pageable(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new BadRequestException("Page must be >= 0 and size must be between 1 and 100.");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private FollowResponse toResponse(Follow follow) {
        return new FollowResponse(
                follow.getId(),
                follow.getFollowerId(),
                follow.getFollowingId(),
                follow.getStatus(),
                follow.getCreatedAt()
        );
    }

    private void publishNewFollowerEvent(Follow follow) {
        eventPublisher.publishEvent(new NotificationEventRequest(
                follow.getId(),
                follow.getFollowingId(),
                follow.getFollowerId(),
                NotificationType.NEW_FOLLOWER,
                follow.getFollowerId()
        ));
    }

    public @Nullable Boolean canViewPosts(UUID viewerId, UUID ownerId) {
        if (viewerId == null || ownerId == null) return false;
        if (viewerId.equals(ownerId)) return true;

        userServiceClient.requireUser(ownerId);
        if (!userServiceClient.isPrivateAccount(ownerId)) return true;

        return repository.existsByFollowerIdAndFollowingIdAndStatus(viewerId, ownerId, FollowStatus.ACCEPTED);
    }
}
