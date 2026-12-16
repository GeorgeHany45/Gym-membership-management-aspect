package com.gym.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gym.common.exception.ErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/** Requires a valid "Authorization: Bearer ..." token on every /api request except /api/auth/**. */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final ObjectMapper mapper = new ObjectMapper();

    public JwtAuthFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/") || path.startsWith("/api/auth/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            reject(request, response, "Missing or malformed Authorization header");
            return;
        }
        String token = header.substring(7).trim();
        TokenClaims claims;
        try {
            claims = jwtUtil.validate(token);
        } catch (IllegalArgumentException e) {
            reject(request, response, e.getMessage());
            return;
        }
        try {
            UserContext.set(claims.userId(), claims.role(), token);
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        ErrorResponse body = ErrorResponse.of(401, "Unauthorized", message, request.getRequestURI());
        mapper.writeValue(response.getOutputStream(), body);
    }
}