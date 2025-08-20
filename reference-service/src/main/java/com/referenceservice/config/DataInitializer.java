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
    
    private static final String SERVICE_USER_USERNAME = "flight-service-user";
    private static final String SERVICE_USER_PASSWORD = "FlightService2024!";
    private static final String SERVICE_USER_EMAIL = "flight-service@fms.internal";

    @Override
    public void run(ApplicationArguments args) {
        createSuperAdminUser();
        createServiceUser();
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

    /**
     * Creates the service user for flight-service authentication
     */
    private void createServiceUser() {
        if (userRepository.findByUsernameIgnoreCase(SERVICE_USER_USERNAME).isEmpty()) {
            log.info("Creating flight service user...");

            User serviceUser = User.builder()
                    .username(SERVICE_USER_USERNAME)
                    .email(SERVICE_USER_EMAIL)
                    .password(passwordEncoder.encode(SERVICE_USER_PASSWORD))
                    .fullName("Flight Service")
                    .role(UserRole.VIEWER)
                    .active(true)
                    .build();

            userRepository.save(serviceUser);

            log.info("Flight service user created successfully!");
            log.info("Service Credentials - Username: {}, Password: {}", SERVICE_USER_USERNAME, SERVICE_USER_PASSWORD);
        } else {
            log.info("Flight service user already exists");
        }
    }
}