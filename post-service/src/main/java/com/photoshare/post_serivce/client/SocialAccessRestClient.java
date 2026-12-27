package com.photoshare.post_serivce.client;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class SocialAccessRestClient {

    private final RestClient restClient;

    public SocialAccessRestClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public boolean canViewPosts(UUID ownerId, String accessToken) {
        Boolean allowed = restClient.get()
                .uri("/api/v1/social/follow/can-view/{ownerId}", ownerId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(Boolean.class);
        return Boolean.TRUE.equals(allowed);
    }

}
