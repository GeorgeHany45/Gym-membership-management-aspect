package com.gym.member.controller;

import com.gym.common.security.UserContext;
import com.gym.member.dto.ProfileUpdateRequest;
import com.gym.member.dto.UserResponse;
import com.gym.member.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final MemberService memberService;

    public UserController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/me")
    public UserResponse getMyProfile() {
        return memberService.getProfile(UserContext.requireUserId());
    }

    @PutMapping("/me")
    public UserResponse updateMyProfile(@Valid @RequestBody ProfileUpdateRequest request) {
        return memberService.updateProfile(UserContext.requireUserId(), request);
    }
}