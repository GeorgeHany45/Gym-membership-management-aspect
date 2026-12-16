package com.gym.member;

import com.gym.common.exception.InvalidOperationException;
import com.gym.common.exception.UnauthorizedException;
import com.gym.common.security.JwtUtil;
import com.gym.member.dto.LoginRequest;
import com.gym.member.dto.RegisterRequest;
import com.gym.member.dto.UserResponse;
import com.gym.member.entity.Member;
import com.gym.member.repository.UserRepository;
import com.gym.member.service.MemberService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    UserRepository users;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    JwtUtil jwtUtil;
    @InjectMocks
    MemberService service;

    @Test
    void registerCreatesMember() {
        when(users.existsByEmail("a@b.com")).thenReturn(false);
        when(passwordEncoder.encode("secret1")).thenReturn("hashed");
        when(users.save(any(Member.class))).thenAnswer(i -> i.getArgument(0));

        UserResponse response = service.register(new RegisterRequest("Ali", "a@b.com", "secret1", "0100"));

        assertEquals("a@b.com", response.email());
        assertEquals("MEMBER", response.role().name());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(users.existsByEmail("a@b.com")).thenReturn(true);
        assertThrows(InvalidOperationException.class,
                () -> service.register(new RegisterRequest("Ali", "a@b.com", "secret1", "0100")));
    }

    @Test
    void loginFailsWithWrongPassword() {
        Member member = new Member();
        member.setEmail("a@b.com");
        member.setPasswordHash("hashed");
        when(users.findByEmail("a@b.com")).thenReturn(Optional.of(member));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(UnauthorizedException.class, () -> service.login(new LoginRequest("a@b.com", "wrong")));
    }
}