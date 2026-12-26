package com.photoshare.social_serivce.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;
import java.util.UUID;

@Component
public class UserServiceRestClient {

    private final RestClient client;
    private final String existsPath;
    private final String profilePath;

    public UserServiceRestClient(
            @Qualifier("userRestClient") RestClient userRestClient,
            @Value("${app.clients.user-exists-path}") String existsPath,
            @Value("${app.clients.user-profile-path:/api/v1/users/{userId}}") String profilePath) {
        this.client = userRestClient;
        this.existsPath = existsPath;
        this.profilePath = profilePath;
    }

    public void requireUser(UUID userId) {
        try {
            Boolean exists = client.get()
                    .uri(existsPath, Map.of("userId", userId))
                    .retrieve()
                    .body(Boolean.class);

            if (!Boolean.TRUE.equals(exists)) {
                throw new IllegalArgumentException("User does not exist: " + userId);
            }
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("User does not exist: " + userId);
            }
            throw ex;
        }
    }

    public boolean isPrivateAccount(UUID userId) {
        try {
            ProfilePrivacyResponse profile = client.get()
                    .uri(profilePath, Map.of("userId", userId))
                    .retrieve()
                    .body(ProfilePrivacyResponse.class);

            if (profile == null) {
                throw new IllegalStateException("User Service returned an empty profile response.");
            }
            return profile.privateAccount();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("User profile does not exist: " + userId);
            }
            throw ex;
        }
    }

    public record ProfilePrivacyResponse(boolean privateAccount) {

    }
}
