package com.photoshare.notification_serivce.service;

import com.photoshare.notification_serivce.dto.request.DeviceTokenRequest;
import com.photoshare.notification_serivce.entity.DeviceToken;
import com.photoshare.notification_serivce.repository.DeviceTokenRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class DeviceTokenService {

    private final DeviceTokenRepository repository;

    public DeviceTokenService(DeviceTokenRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void register(UUID userId, @Valid DeviceTokenRequest request) {

        DeviceToken token = repository.findByFcmToken(request.token).orElseGet(DeviceToken::new);
        token.setUserId(userId);
        token.setFcmToken(request.token);
        token.setPlatform(request.platform.toUpperCase());
        token.setActive(true);
        repository.save(token);
    }

    @Transactional
    public void unregister(UUID userId, String fcmToken) {

        repository.findByFcmTokenAndUserId(fcmToken, userId).ifPresent(token -> {
            token.setActive(false);
            repository.save(token);
        });
    }
}
