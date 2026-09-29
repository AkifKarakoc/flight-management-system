package com.referenceservice.config;

import com.referenceservice.entity.User;
import com.referenceservice.entity.enums.UserRole;
import com.referenceservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data initializer that creates essential system data on application startup.
 * Creates the immutable SUPER_ADMIN user if none exists.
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

    @Value("${SUPERADMIN_PASSWORD:}")
    private String superAdminPassword;

    @Value("${SERVICE_PASSWORD:}")
    private String serviceUserPassword;

    @Value("${OPERATOR_PASSWORD:}")
    private String operatorPassword;

    @Value("${VIEWER_PASSWORD:}")
    private String viewerPassword;

    private static final String SUPER_ADMIN_USERNAME = "superadmin";
    private static final String SUPER_ADMIN_EMAIL = "superadmin@fms.local";
    
    private static final String SERVICE_USER_USERNAME = "flight-service-user";
    private static final String SERVICE_USER_EMAIL = "flight-service@fms.internal";

    private static final String OPERATOR_USERNAME = "operator";
    private static final String OPERATOR_EMAIL = "operator@fms.local";

    private static final String VIEWER_USERNAME = "viewer";
    private static final String VIEWER_EMAIL = "viewer@fms.local";

    @Override
    public void run(ApplicationArguments args) {
        createSuperAdminUser();
        createServiceUser();
        createOperatorUser();
        createViewerUser();
    }

    /**
     * Ensures a SUPER_ADMIN user exists.
     * Existence is decided by role, not by username. If a legacy "superadmin" account
     * exists without the role it is promoted; otherwise a new one is created.
     * Startup fails when no super admin exists and no password is configured, since
     * nobody would be able to manage users.
     */
    private void createSuperAdminUser() {
        if (userRepository.existsByRole(UserRole.SUPER_ADMIN)) {
            log.info("Super admin user already exists");
            return;
        }

        var legacy = userRepository.findByUsernameIgnoreCase(SUPER_ADMIN_USERNAME);
        if (legacy.isPresent()) {
            User user = legacy.get();
            user.setRole(UserRole.SUPER_ADMIN);
            user.setActive(true);
            userRepository.save(user);
            log.info("Existing '{}' account promoted to SUPER_ADMIN", SUPER_ADMIN_USERNAME);
            return;
        }

        if (superAdminPassword == null || superAdminPassword.isBlank()) {
            throw new IllegalStateException(
                    "No SUPER_ADMIN user exists and SUPERADMIN_PASSWORD is not set; cannot start");
        }

        log.info("Creating super admin user...");

        User superAdmin = User.builder()
                .username(SUPER_ADMIN_USERNAME)
                .email(SUPER_ADMIN_EMAIL)
                .password(passwordEncoder.encode(superAdminPassword))
                .fullName("Super Administrator")
                .role(UserRole.SUPER_ADMIN)
                .active(true)
                .build();

        userRepository.save(superAdmin);

        log.info("Super admin user created successfully!");
    }

    /**
     * Creates the service user for flight-service authentication
     */
    private void createServiceUser() {
        if (serviceUserPassword == null || serviceUserPassword.isBlank()) {
            log.warn("SERVICE_PASSWORD is not set; skipping flight service user creation");
            return;
        }

        if (userRepository.findByUsernameIgnoreCase(SERVICE_USER_USERNAME).isEmpty()) {
            log.info("Creating flight service user...");

            User serviceUser = User.builder()
                    .username(SERVICE_USER_USERNAME)
                    .email(SERVICE_USER_EMAIL)
                    .password(passwordEncoder.encode(serviceUserPassword))
                    .fullName("Flight Service")
                    .role(UserRole.VIEWER)
                    .active(true)
                    .build();

            userRepository.save(serviceUser);

            log.info("Flight service user created successfully!");
        } else {
            log.info("Flight service user already exists");
        }
    }

    /**
     * Creates the operator user if it doesn't exist
     */
    private void createOperatorUser() {
        if (operatorPassword == null || operatorPassword.isBlank()) {
            log.warn("OPERATOR_PASSWORD is not set; skipping operator user creation");
            return;
        }

        if (userRepository.findByUsernameIgnoreCase(OPERATOR_USERNAME).isEmpty()) {
            log.info("Creating operator user...");

            User operator = User.builder()
                    .username(OPERATOR_USERNAME)
                    .email(OPERATOR_EMAIL)
                    .password(passwordEncoder.encode(operatorPassword))
                    .fullName("Operator")
                    .role(UserRole.OPERATOR)
                    .active(true)
                    .build();

            userRepository.save(operator);

            log.info("Operator user created successfully!");
        } else {
            log.info("Operator user already exists");
        }
    }

    /**
     * Creates the viewer user if it doesn't exist
     */
    private void createViewerUser() {
        if (viewerPassword == null || viewerPassword.isBlank()) {
            log.warn("VIEWER_PASSWORD is not set; skipping viewer user creation");
            return;
        }

        if (userRepository.findByUsernameIgnoreCase(VIEWER_USERNAME).isEmpty()) {
            log.info("Creating viewer user...");

            User viewer = User.builder()
                    .username(VIEWER_USERNAME)
                    .email(VIEWER_EMAIL)
                    .password(passwordEncoder.encode(viewerPassword))
                    .fullName("Viewer")
                    .role(UserRole.VIEWER)
                    .active(true)
                    .build();

            userRepository.save(viewer);

            log.info("Viewer user created successfully!");
        } else {
            log.info("Viewer user already exists");
        }
    }
}