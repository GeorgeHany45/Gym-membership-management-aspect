package com.gym.member.dto;

import com.gym.common.security.Role;
import com.gym.member.entity.User;

public record UserResponse(Long userId, String name, String email, String phone, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getUserId(), user.getName(), user.getEmail(), user.getPhone(), user.getRole());
    }
}