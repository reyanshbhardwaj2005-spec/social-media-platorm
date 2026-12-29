package com.photoshare.message_service.config;

import com.photoshare.message_service.service.TokenRevocationService;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    private final TokenRevocationService revocation;
    private final JwtDecoder decoder;

    public WebSocketConfig(TokenRevocationService revocation, JwtDecoder decoder) {
        this.revocation = revocation;
        this.decoder = decoder;
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*");
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app");
        registry.enableSimpleBroker("/queue", "/topic");
        registry.setUserDestinationPrefix("/user");
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
                if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
                    String auth = accessor.getFirstNativeHeader("Authorization");
                    if (auth == null || !auth.startsWith("Bearer "))
                        throw new IllegalArgumentException("Missing STOMP bearer token.");
                    Jwt jwt = decoder.decode(auth.substring(7));
                    if (revocation.isRevoked(jwt.getId()))
                        throw new IllegalArgumentException("Access token has been revoked.");
                    accessor.setUser(new UsernamePasswordAuthenticationToken(
                            jwt.getSubject(), null, AuthorityUtils.createAuthorityList("ROLE_USER")));
                }
                if (accessor != null && accessor.getUser() == null &&
                        (StompCommand.SEND.equals(accessor.getCommand()) ||
                                StompCommand.SUBSCRIBE.equals(accessor.getCommand()))) {
                    throw new IllegalArgumentException("Unauthenticated WebSocket frame.");
                }
                return message;
            }
        });
    }
}
