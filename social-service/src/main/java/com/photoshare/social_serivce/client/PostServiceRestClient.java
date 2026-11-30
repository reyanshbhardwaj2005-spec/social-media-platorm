package com.photoshare.social_serivce.client;

import com.photoshare.social_serivce.dto.response.PostOwnerResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class PostServiceRestClient {

    private final RestClient client;
    private final String existsPath;
    private final String postDetailsPath;
    private final String feedPath;

    public PostServiceRestClient(
            @Qualifier("postRestClient") RestClient postRestClient,
            @Value("${app.clients.post-exists-path}") String existsPath,
            @Value("${app.clients.post-details-path}") String postDetailsPath,
            @Value("${app.clients.post-feed-path}") String feedPath) {
        this.client = postRestClient;
        this.existsPath = existsPath;
        this.postDetailsPath = postDetailsPath;
        this.feedPath = feedPath;
    }

    public void requirePost(UUID postId) {
        try {
            Boolean exists = client.get()
                    .uri(existsPath, Map.of("postId", postId))
                    .retrieve()
                    .body(Boolean.class);
            if (!Boolean.TRUE.equals(exists)) {
                throw new IllegalArgumentException("Post does not exist: " + postId);
            }
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("Post does not exist: " + postId);
            }
            throw ex;
        }
    }

    public UUID getPostOwnerId(UUID postId) {
        try {
            PostOwnerResponse response = client.get()
                    .uri(postDetailsPath, Map.of("postId", postId))
                    .retrieve()
                    .body(PostOwnerResponse.class);

            if (response == null || response.userId() == null) {
                throw new IllegalStateException("Post Service returned no owner for post " + postId);
            }
            return response.userId();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                throw new IllegalArgumentException("Post does not exist: " + postId);
            }
            throw ex;
        }
    }

    public Map<String, Object> getFeed(List<UUID> userIds, int page, int size, String accessToken) {
        return client.get()
                .uri(uri -> uri.path(feedPath)
                        .queryParam("userIds", userIds.stream().map(UUID::toString).toArray())
                        .queryParam("page", page)
                        .queryParam("size", size)
                        .build())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() { });
    }
}
