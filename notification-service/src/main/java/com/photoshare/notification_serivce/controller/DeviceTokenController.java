package com.photoshare.notification_serivce.controller;

import com.photoshare.notification_serivce.dto.request.DeviceTokenRequest;
import com.photoshare.notification_serivce.service.DeviceTokenService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/notifications/devices")
public class DeviceTokenController {

    private final DeviceTokenService service;

    public DeviceTokenController(DeviceTokenService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Void> register(@AuthenticationPrincipal Jwt jwt,
                                         @Valid @RequestBody DeviceTokenRequest request) {
        service.register(userId(jwt), request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> unregister(@AuthenticationPrincipal Jwt jwt, @RequestBody Map<String, String> body) {

        String token = body.get("token");

        if (token == null || token.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        service.unregister(userId(jwt), token);
        return ResponseEntity.noContent().build();
    }

    private UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

}
