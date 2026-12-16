package com.gym.common.dto;

/** Contract between services: what other services may know about a member. */
public record MemberDto(Long id, String name, String email, String phone) {
}