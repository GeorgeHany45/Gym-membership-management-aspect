package com.gym.member.entity;

import com.gym.common.security.Role;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("TRAINER")
public class Trainer extends User {

    private String specialty;

    public Trainer() {
        setRole(Role.TRAINER);
    }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
}