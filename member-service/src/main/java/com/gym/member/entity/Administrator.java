package com.gym.member.entity;

import com.gym.common.security.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Administrator extends User {

    public Administrator() {
        setRole(Role.ADMIN);
    }
}