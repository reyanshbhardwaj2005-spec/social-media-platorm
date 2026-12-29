package com.photoshare.notification_serivce.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Component
public class InternalServiceTokenFilter extends OncePerRequestFilter {

    private static final String INTERNAL_PATH = "/internal/";
    private static final String HEADER = "X-INTERNAL-SERVICE-TOKEN";

    private final byte[] expectedToken;

    public InternalServiceTokenFilter(
            @Value("${app.security.internal-token}") String expectedToken) {
        if (expectedToken == null || expectedToken.isBlank()) {
            throw new IllegalArgumentException("NOTIFICATION_SERVICE_TOKEN must be configured.");
        }
        this.expectedToken = expectedToken.getBytes(StandardCharsets.UTF_8);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        System.out.println("\n===== INTERNAL SERVICE FILTER =====");
        System.out.println("URI: " + request.getRequestURI());

        if (!request.getRequestURI().startsWith(INTERNAL_PATH)) {
            filterChain.doFilter(request, response);
            return;
        }

        String supplied = request.getHeader(HEADER);

        System.out.println("Header present: " + (supplied != null));
        System.out.println("Expected token length: " + expectedToken.length);
        System.out.println("Supplied token length: " +
                (supplied == null ? -1 :
                        supplied.getBytes(StandardCharsets.UTF_8).length));

        if (supplied == null || !MessageDigest.isEqual(
                expectedToken,
                supplied.getBytes(StandardCharsets.UTF_8))) {

            System.out.println("INTERNAL AUTHENTICATION FAILED");

            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid internal service credential."
            );
            return;
        }

        System.out.println("INTERNAL AUTHENTICATION SUCCESSFUL");

        var authentication = new UsernamePasswordAuthenticationToken(
                "message-service",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_INTERNAL_SERVICE"))
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
