package com.gym.member.entity;

import com.gym.common.security.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("MEMBER")
public class Member extends User {

    private LocalDate joinDate;

    public Member() {
        setRole(Role.MEMBER);
    }

    public LocalDate getJoinDate() { return joinDate; }
    public void setJoinDate(LocalDate joinDate) { this.joinDate = joinDate; }
}