package com.photoshare.post_serivce.config;

import com.photoshare.post_serivce.client.SocialAccessRestClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean("socialAccessRestClient")
    public RestClient socialAccessRestClient(
            RestClient.Builder builder,
            @Value("${app.social.base-url:http://localhost:8085}") String socialBaseUrl) {
        return builder.clone().baseUrl(socialBaseUrl).build();
    }

    @Bean
    public SocialAccessRestClient socialAccessClient(
            @Qualifier("socialAccessRestClient") RestClient client) {

        return new SocialAccessRestClient(client);
    }
}
