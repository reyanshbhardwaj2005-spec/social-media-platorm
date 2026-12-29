package com.photoshare.message_service.service;

import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class TokenRevocationService {

    private static final String PREFIX = "revoked:";
    private final StringRedisTemplate redis;

    public TokenRevocationService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public boolean isRevoked(String jti) {
        return jti == null || jti.isBlank() || Boolean.TRUE.equals(redis.hasKey(PREFIX + jti));
    }
}
