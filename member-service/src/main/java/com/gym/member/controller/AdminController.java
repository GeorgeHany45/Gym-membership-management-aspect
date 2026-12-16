package com.gym.member.controller;

import com.gym.common.dto.MemberDto;
import com.gym.member.dto.RegisterTrainerRequest;
import com.gym.member.dto.UserResponse;
import com.gym.member.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class AdminController {

    private final MemberService memberService;

    public AdminController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping("/admin/trainers")
    public ResponseEntity<UserResponse> registerTrainer(@Valid @RequestBody RegisterTrainerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(memberService.registerTrainer(request));
    }

    @GetMapping("/members")
    public List<UserResponse> listMembers() {
        return memberService.listMembers();
    }

    /** Called by the other services. */
    @GetMapping("/members/{id}")
    public MemberDto getMember(@PathVariable Long id) {
        return memberService.getMember(id);
    }
}