package com.referenceservice.service;

import com.referenceservice.entity.User;
import com.referenceservice.entity.enums.UserRole;
import com.referenceservice.exception.ResourceNotFoundException;
import com.referenceservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for managing User entities and business operations.
 * Provides CRUD operations with special protection for the SUPER_ADMIN user.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Creates a new user with encrypted password
     *
     * @param user the user to create
     * @return created user
     * @throws IllegalArgumentException if username or email already exists
     */
    @Transactional
    public User createUser(User user) {
        log.info("Creating new user with username: {}", user.getUsername());

        rejectSuperAdminRole(user);
        validateUniqueConstraints(user);

        // Encrypt password
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);
        log.info("Successfully created user with ID: {} and username: {}",
                savedUser.getId(), savedUser.getUsername());

        return savedUser;
    }

    /**
     * Updates an existing user
     * Super admin user cannot be modified
     *
     * @param id the user ID to update
     * @param updatedUser the updated user data
     * @return updated user
     * @throws RuntimeException if user not found or if trying to modify super admin
     */
    @Transactional
    public User updateUser(Long id, User updatedUser) {
        log.info("Updating user with ID: {}", id);

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        // Protect super admin user
        if (isSuperAdmin(existingUser)) {
            throw new IllegalArgumentException("Super admin user cannot be modified");
        }

        rejectSuperAdminRole(updatedUser);
        validateUniqueConstraintsForUpdate(updatedUser, id);

        // Update fields (excluding password if not provided)
        existingUser.setUsername(updatedUser.getUsername());
        existingUser.setEmail(updatedUser.getEmail());
        existingUser.setFullName(updatedUser.getFullName());
        existingUser.setRole(updatedUser.getRole());
        existingUser.setActive(updatedUser.getActive());

        // Update password only if provided
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        User savedUser = userRepository.save(existingUser);
        log.info("Successfully updated user with ID: {}", id);

        return savedUser;
    }

    /**
     * Retrieves a user by ID
     *
     * @param id the user ID
     * @return user
     * @throws RuntimeException if user not found
     */
    public User getUserById(Long id) {
        log.debug("Retrieving user with ID: {}", id);

        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    /**
     * Retrieves a user by username
     *
     * @param username the username
     * @return user
     * @throws RuntimeException if user not found
     */
    public User getUserByUsername(String username) {
        log.debug("Retrieving user with username: {}", username);

        return userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    /**
     * Retrieves all active users
     *
     * @return list of active users
     */
    public List<User> getAllActiveUsers() {
        log.debug("Retrieving all active users");
        return userRepository.findByActiveTrue();
    }

    /**
     * Retrieves all users (active and inactive), ordered by username
     *
     * @return list of all users
     */
    public List<User> getAllUsers() {
        log.debug("Retrieving all users");
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "username"));
    }

    /**
     * Retrieves users by role
     *
     * @param role the user role
     * @param active the active status
     * @return list of users with specified role
     */
    public List<User> getUsersByRole(UserRole role, Boolean active) {
        log.debug("Retrieving users by role: {} and active: {}", role, active);
        return userRepository.findByRoleAndActive(role, active);
    }

    /**
     * Deactivates a user
     * Super admin user cannot be deactivated
     *
     * @param id the user ID to deactivate
     * @throws RuntimeException if user not found or if trying to deactivate super admin
     */
    @Transactional
    public void deactivateUser(Long id) {
        log.info("Deactivating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        // Protect super admin user
        if (isSuperAdmin(user)) {
            throw new IllegalArgumentException("Super admin user cannot be deactivated");
        }

        user.setActive(false);
        userRepository.save(user);

        log.info("Successfully deactivated user with ID: {}", id);
    }

    /**
     * Permanently deletes a user
     * Super admin user cannot be deleted
     *
     * @param id the user ID to delete
     * @throws RuntimeException if user not found or if trying to delete super admin
     */
    @Transactional
    public void deleteUser(Long id) {
        log.info("Permanently deleting user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        // Protect super admin user
        if (isSuperAdmin(user)) {
            throw new IllegalArgumentException("Super admin user cannot be deleted");
        }

        userRepository.delete(user);
        log.info("Successfully deleted user with ID: {}", id);
    }

    /**
     * Checks if user holds the SUPER_ADMIN role
     *
     * @param user the user to check
     * @return true if user is super admin
     */
    public static boolean isSuperAdmin(User user) {
        return user != null && user.getRole() == UserRole.SUPER_ADMIN;
    }

    /**
     * The SUPER_ADMIN role is created once at startup and can never be assigned through the API
     */
    private void rejectSuperAdminRole(User user) {
        if (user.getRole() == UserRole.SUPER_ADMIN) {
            throw new IllegalArgumentException("SUPER_ADMIN role cannot be assigned");
        }
    }

    /**
     * Validates unique constraints for user creation
     */
    private void validateUniqueConstraints(User user) {
        if (userRepository.findByUsernameIgnoreCase(user.getUsername()).isPresent()) {
            throw new IllegalArgumentException("Username '" + user.getUsername() + "' already exists");
        }

        if (userRepository.findByEmailIgnoreCase(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email '" + user.getEmail() + "' already exists");
        }
    }

    /**
     * Validates unique constraints for user update
     */
    private void validateUniqueConstraintsForUpdate(User user, Long excludeId) {
        if (userRepository.existsByUsernameIgnoreCaseAndIdNot(user.getUsername(), excludeId)) {
            throw new IllegalArgumentException("Another user with username '" + user.getUsername() + "' already exists");
        }

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(user.getEmail(), excludeId)) {
            throw new IllegalArgumentException("Another user with email '" + user.getEmail() + "' already exists");
        }
    }
}