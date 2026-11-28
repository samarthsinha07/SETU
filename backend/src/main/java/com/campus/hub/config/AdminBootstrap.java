package com.campus.hub.config;

import com.campus.hub.entity.User;
import com.campus.hub.entity.enums.UserRole;
import com.campus.hub.entity.enums.UserStatus;
import com.campus.hub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("prod")
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    @Value("${ADMIN_EMAIL}") private String adminEmail;
    @Value("${ADMIN_PASSWORD}") private String adminPassword;

    public AdminBootstrap(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (adminPassword == null || adminPassword.length() < 12) {
            throw new IllegalStateException("ADMIN_PASSWORD must contain at least 12 characters");
        }
        if (users.findByEmail(adminEmail).isPresent()) return;
        User admin = new User();
        admin.setEmail(adminEmail);
        admin.setPasswordHash(encoder.encode(adminPassword));
        admin.setFirstName("Platform");
        admin.setLastName("Administrator");
        admin.setRole(UserRole.ADMIN);
        admin.setStatus(UserStatus.ACTIVE);
        users.save(admin);
    }
}
