package com.gym.subscription.client;

import com.gym.common.dto.MemberDto;
import com.gym.common.exception.ResourceNotFoundException;
import com.gym.common.exception.ServiceUnavailableException;
import com.gym.common.security.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class MemberClient {

    private final RestClient client;
    private final JwtUtil jwtUtil;

    public MemberClient(RestClient.Builder builder, JwtUtil jwtUtil, @Value("${services.member-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
        this.jwtUtil = jwtUtil;
    }

    /** Asks the Member Service for a member; throws ResourceNotFoundException if there is none. */
    public MemberDto getMember(Long memberId) {
        try {
            return client.get()
                    .uri("/api/members/{id}", memberId)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + jwtUtil.currentOrSystemToken())
                    .retrieve()
                    .body(MemberDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Member " + memberId + " not found");
        } catch (RestClientException e) {
            throw new ServiceUnavailableException("Member service is unavailable");
        }
    }
}