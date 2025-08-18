package com.referenceservice.config;

import com.referenceservice.entity.User;
import com.referenceservice.entity.enums.UserRole;
import com.referenceservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data initializer that creates essential system data on application startup.
 * Creates the immutable super admin user if it doesn't exist.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String SUPER_ADMIN_USERNAME = "superadmin";
    private static final String SUPER_ADMIN_PASSWORD = "SuperAdmin123!";
    private static final String SUPER_ADMIN_EMAIL = "superadmin@fms.local";

    @Override
    public void run(ApplicationArguments args) {
        createSuperAdminUser();
    }

    /**
     * Creates the super admin user if it doesn't exist
     */
    private void createSuperAdminUser() {
        if (userRepository.findByUsernameIgnoreCase(SUPER_ADMIN_USERNAME).isEmpty()) {
            log.info("Creating super admin user...");

            User superAdmin = User.builder()
                    .username(SUPER_ADMIN_USERNAME)
                    .email(SUPER_ADMIN_EMAIL)
                    .password(passwordEncoder.encode(SUPER_ADMIN_PASSWORD))
                    .fullName("Super Administrator")
                    .role(UserRole.ADMIN)
                    .active(true)
                    .build();

            userRepository.save(superAdmin);

            log.info("Super admin user created successfully!");
            log.info("Credentials - Username: {}, Password: {}", SUPER_ADMIN_USERNAME, SUPER_ADMIN_PASSWORD);
        } else {
            log.info("Super admin user already exists");
        }
    }
}