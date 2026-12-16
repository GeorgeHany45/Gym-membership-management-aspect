package com.gym.member.dto;

import com.gym.common.security.Role;

public record LoginResponse(String token, Long userId, Role role) {

    @Override
    public String toString() {
        return "LoginResponse[userId=" + userId + ", role=" + role + "]";
    }
}