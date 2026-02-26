package com.ticketbooking.config;

import com.ticketbooking.domain.entity.User;
import com.ticketbooking.domain.enums.Role;
import com.ticketbooking.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs once on every startup.
 * Creates the default admin user if it doesn't exist yet.
 * Using an ApplicationRunner (not a SQL migration) ensures the password is
 * always encoded with the live BCryptPasswordEncoder — no hash guessing.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private static final String ADMIN_EMAIL    = "admin@ticketbooking.com";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String ADMIN_NAME     = "System Admin";

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (!userRepository.existsByEmail(ADMIN_EMAIL)) {
            User admin = User.builder()
                    .email(ADMIN_EMAIL)
                    .password(passwordEncoder.encode(ADMIN_PASSWORD))
                    .fullName(ADMIN_NAME)
                    .role(Role.ADMIN)
                    .emailVerified(true)
                    .build();
            userRepository.save(admin);
            log.info("✅ Default admin user created: {}", ADMIN_EMAIL);
        } else {
            // Always sync the password so a stale SQL hash never blocks login
            User admin = userRepository.findByEmail(ADMIN_EMAIL).get();
            admin.setPassword(passwordEncoder.encode(ADMIN_PASSWORD));
            userRepository.save(admin);
            log.info("🔄 Admin password refreshed for: {}", ADMIN_EMAIL);
        }
    }
}
