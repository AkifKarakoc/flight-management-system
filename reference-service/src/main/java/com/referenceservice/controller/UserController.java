package com.referenceservice.controller;

import com.referenceservice.dto.request.UserRequest;
import com.referenceservice.dto.response.UserResponse;
import com.referenceservice.entity.User;
import com.referenceservice.entity.enums.UserRole;
import com.referenceservice.mapper.UserMapper;
import com.referenceservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for User management operations.
 * Provides endpoints for user CRUD operations following reference-service patterns.
 * Access restricted to ADMIN users only.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    /**
     * Creates a new user
     * Following reference-service controller pattern
     *
     * @param request the user creation request
     * @return created user response with HTTP 201 status
     */
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest request) {
        log.info("Received request to create user: {}", request.getUsername());

        User user = userMapper.toEntity(request);
        User createdUser = userService.createUser(user);
        UserResponse response = userMapper.toResponse(createdUser);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Updates an existing user
     *
     * @param id the user ID to update
     * @param request the user update request
     * @return updated user response
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserRequest request) {

        log.info("Received request to update user with ID: {}", id);

        User user = userMapper.toEntity(request);
        User updatedUser = userService.updateUser(id, user);
        UserResponse response = userMapper.toResponse(updatedUser);

        return ResponseEntity.ok(response);
    }

    /**
     * Gets user by ID
     *
     * @param id the user ID
     * @return user response
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        log.debug("Received request to get user with ID: {}", id);

        User user = userService.getUserById(id);
        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity.ok(response);
    }

    /**
     * Gets user by username
     *
     * @param username the username
     * @return user response
     */
    @GetMapping("/username/{username}")
    public ResponseEntity<UserResponse> getUserByUsername(@PathVariable String username) {
        log.debug("Received request to get user with username: {}", username);

        User user = userService.getUserByUsername(username);
        UserResponse response = userMapper.toResponse(user);

        return ResponseEntity.ok(response);
    }

    /**
     * Gets all active users
     *
     * @return list of active users
     */
    @GetMapping("/active")
    public ResponseEntity<List<UserResponse>> getAllActiveUsers() {
        log.debug("Received request to get all active users");

        List<User> users = userService.getAllActiveUsers();
        List<UserResponse> responses = userMapper.toResponse(users);

        return ResponseEntity.ok(responses);
    }

    /**
     * Gets users by role
     *
     * @param role the user role filter
     * @param active the active status filter (optional, defaults to true)
     * @return list of users with specified role and status
     */
    @GetMapping("/role/{role}")
    public ResponseEntity<List<UserResponse>> getUsersByRole(
            @PathVariable UserRole role,
            @RequestParam(defaultValue = "true") Boolean active) {
        
        log.debug("Received request to get users by role: {} and active: {}", role, active);

        List<User> users = userService.getUsersByRole(role, active);
        List<UserResponse> responses = userMapper.toResponse(users);

        return ResponseEntity.ok(responses);
    }

    /**
     * Deactivates a user
     *
     * @param id the user ID to deactivate
     * @return no content response
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id) {
        log.info("Received request to deactivate user with ID: {}", id);

        userService.deactivateUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Permanently deletes a user
     *
     * @param id the user ID to delete
     * @return no content response
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        log.info("Received request to delete user with ID: {}", id);

        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Checks if user is super admin
     *
     * @param username the username to check
     * @return true if user is super admin
     */
    @GetMapping("/is-superadmin/{username}")
    public ResponseEntity<Boolean> isSuperAdmin(@PathVariable String username) {
        log.debug("Checking if user {} is super admin", username);

        boolean isSuperAdmin = userService.isSuperAdmin(username);
        return ResponseEntity.ok(isSuperAdmin);
    }
}