package com.photoshare.notification_serivce.repository;

import com.photoshare.notification_serivce.dto.request.DeviceTokenRequest;
import com.photoshare.notification_serivce.entity.DeviceToken;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeviceTokenRepository extends JpaRepository<DeviceToken, UUID> {

    Optional<DeviceToken> findByFcmToken(String fcmToken);

    List<DeviceToken> findAllByUserIdAndActiveTrue(UUID userId);

    Optional<DeviceToken> findByFcmTokenAndUserId(String fcmToken, UUID userId);

}
