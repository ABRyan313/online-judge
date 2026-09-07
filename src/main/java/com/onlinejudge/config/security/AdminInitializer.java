package com.onlinejudge.config.security;

import com.onlinejudge.model.UserEntity;
import com.onlinejudge.repository.UserRepository;
import com.onlinejudge.security.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Initializes the default administrator account when the application starts.
 *
 * <p>If an administrator with the configured email already exists, the
 * initialization is skipped. Otherwise, a new administrator account is
 * created using the credentials configured under {@code app.admin}.</p>
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    CommandLineRunner createAdmin() {
        return args -> {

            if (userRepository.existsByEmail(adminEmail)) {
                log.info("Admin user already exists. Skipping admin initialization.");
                return;
            }

            UserEntity admin = new UserEntity();

            admin.setEmail(adminEmail);
            admin.setUsername(adminUsername);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setProvider("local");
            admin.setRole(Role.ROLE_ADMIN);

            userRepository.save(admin);

            log.info("Default admin user created successfully.");
        };
    }
}