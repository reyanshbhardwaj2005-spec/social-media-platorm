package com.photoshare.user_service.client;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class SocialServiceRestClient {

    private final RestClient client;

    public SocialServiceRestClient(@Qualifier("socialRestClient") RestClient client) {
        this.client = client;
    }

}
