package com.gym.common.subscription;

import com.gym.common.exception.ServiceUnavailableException;
import com.gym.common.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Asks the Subscription Service whether a member has an active subscription. */
@Component
public class SubscriptionCheckClient {

    private final RestClient client;
    private final JwtUtil jwtUtil;

    public SubscriptionCheckClient(RestClient.Builder builder, JwtUtil jwtUtil,
                                   @Value("${services.subscription-url:http://localhost:8082}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
        this.jwtUtil = jwtUtil;
    }

    public boolean isActive(Long memberId) {
        try {
            Boolean active = client.get()
                    .uri("/api/subscriptions/member/{id}/active", memberId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUtil.currentOrSystemToken())
                    .retrieve()
                    .body(Boolean.class);
            return Boolean.TRUE.equals(active);
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Subscription service is unavailable");
        }
    }
}