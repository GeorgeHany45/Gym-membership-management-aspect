package com.gym.member.config;

import com.gym.member.entity.Administrator;
import com.gym.member.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the default administrator: admin@gym.com / admin123 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!users.existsByEmail("admin@gym.com")) {
            Administrator admin = new Administrator();
            admin.setName("Gym Admin");
            admin.setEmail("admin@gym.com");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setPhone("0000000000");
            users.save(admin);
            log.info("Default admin created: admin@gym.com / admin123");
        }
    }
}