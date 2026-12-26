package com.photoshare.social_serivce.repository;

import com.photoshare.social_serivce.entity.Follow;
import com.photoshare.social_serivce.enums.FollowStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FollowRepository extends JpaRepository<Follow, UUID> {

    Page<Follow> findAllByFollowerIdAndStatus(
            UUID followerId,
            FollowStatus status,
            Pageable pageable
    );

    Page<Follow> findAllByFollowingIdAndStatus(
            UUID followingId, FollowStatus status, Pageable pageable
    );

    boolean existsByFollowerIdAndFollowingId(
            UUID followerId, UUID followingId
    );

    boolean existsByFollowerIdAndFollowingIdAndStatus(
            UUID followerId, UUID followingId, FollowStatus status
    );

    Optional<Follow> findByFollowerIdAndFollowingId(
            UUID followerId, UUID followingId
    );

    Optional<Follow> findByFollowerIdAndFollowingIdAndStatus(
            UUID followerId, UUID followingId, FollowStatus status
    );

    void deleteByFollowerIdAndFollowingId(UUID followerId, UUID followingId);

    long countByFollowingIdAndStatus(UUID followingId, FollowStatus status);

    long countByFollowerIdAndStatus(UUID followerId, FollowStatus status);
}
