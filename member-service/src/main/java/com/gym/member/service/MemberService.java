package com.gym.member.service;

import com.gym.common.dto.MemberDto;
import com.gym.common.exception.InvalidOperationException;
import com.gym.common.exception.ResourceNotFoundException;
import com.gym.common.exception.UnauthorizedException;
import com.gym.common.security.JwtUtil;
import com.gym.common.security.RequiresRole;
import com.gym.common.security.Role;
import com.gym.member.dto.LoginRequest;
import com.gym.member.dto.LoginResponse;
import com.gym.member.dto.ProfileUpdateRequest;
import com.gym.member.dto.RegisterRequest;
import com.gym.member.dto.RegisterTrainerRequest;
import com.gym.member.dto.UserResponse;
import com.gym.member.entity.Member;
import com.gym.member.entity.Trainer;
import com.gym.member.entity.User;
import com.gym.member.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MemberService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public MemberService(UserRepository users, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /** FR1 - public: anyone can register as a member. */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new InvalidOperationException("Email is already registered");
        }
        Member member = new Member();
        member.setName(request.name());
        member.setEmail(request.email());
        member.setPasswordHash(passwordEncoder.encode(request.password()));
        member.setPhone(request.phone());
        member.setJoinDate(LocalDate.now());
        return UserResponse.from(users.save(member));
    }

    /** FR4 */
    @RequiresRole(Role.ADMIN)
    @Transactional
    public UserResponse registerTrainer(RegisterTrainerRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new InvalidOperationException("Email is already registered");
        }
        Trainer trainer = new Trainer();
        trainer.setName(request.name());
        trainer.setEmail(request.email());
        trainer.setPasswordHash(passwordEncoder.encode(request.password()));
        trainer.setPhone(request.phone());
        trainer.setSpecialty(request.specialty());
        return UserResponse.from(users.save(trainer));
    }

    /** FR2 - public: returns a JWT token. */
    public LoginResponse login(LoginRequest request) {
        User user = users.findByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        String token = jwtUtil.createToken(user.getUserId(), user.getRole());
        return new LoginResponse(token, user.getUserId(), user.getRole());
    }

    /** FR3 */
    @RequiresRole({Role.MEMBER, Role.TRAINER, Role.ADMIN})
    public UserResponse getProfile(Long userId) {
        return UserResponse.from(findUser(userId));
    }

    /** FR3 */
    @RequiresRole({Role.MEMBER, Role.TRAINER, Role.ADMIN})
    @Transactional
    public UserResponse updateProfile(Long userId, ProfileUpdateRequest request) {
        User user = findUser(userId);
        user.setName(request.name());
        user.setPhone(request.phone());
        return UserResponse.from(users.save(user));
    }

    /** Used by the other services to check that a member exists. */
    @RequiresRole({Role.MEMBER, Role.TRAINER, Role.ADMIN, Role.SYSTEM})
    public MemberDto getMember(Long memberId) {
        User user = users.findByUserIdAndRole(memberId, Role.MEMBER)
                .orElseThrow(() -> new ResourceNotFoundException("Member " + memberId + " not found"));
        return new MemberDto(user.getUserId(), user.getName(), user.getEmail(), user.getPhone());
    }

    /** FR19 (members part) */
    @RequiresRole(Role.ADMIN)
    public List<UserResponse> listMembers() {
        return users.findByRole(Role.MEMBER).stream().map(UserResponse::from).toList();
    }

    private User findUser(Long userId) {
        return users.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " not found"));
    }
}