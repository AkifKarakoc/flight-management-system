package com.referenceservice.repository;

import com.referenceservice.entity.User;
import com.referenceservice.entity.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User entity providing data access operations.
 * Extends JpaRepository to provide standard CRUD operations with additional
 * custom query methods for authentication and user management.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by username (case-insensitive)
     * Used for authentication
     *
     * @param username the username to search for
     * @return Optional containing the user if found
     */
    @Query("SELECT u FROM User u WHERE UPPER(u.username) = UPPER(:username)")
    Optional<User> findByUsernameIgnoreCase(@Param("username") String username);

    /**
     * Finds a user by email (case-insensitive)
     *
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    @Query("SELECT u FROM User u WHERE UPPER(u.email) = UPPER(:email)")
    Optional<User> findByEmailIgnoreCase(@Param("email") String email);

    /**
     * Finds all active users
     *
     * @return List of active users
     */
    List<User> findByActiveTrue();

    /**
     * Finds users by role and active status
     *
     * @param role the user role to filter by
     * @param active the active status to filter by
     * @return List of users with the specified role and status
     */
    List<User> findByRoleAndActive(UserRole role, Boolean active);

    /**
     * Checks if a user with the given username exists (excluding the specified ID)
     * Used for uniqueness validation during updates
     *
     * @param username the username to check
     * @param id the ID to exclude from the check
     * @return true if another user with the same username exists
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE UPPER(u.username) = UPPER(:username) AND u.id != :id")
    boolean existsByUsernameIgnoreCaseAndIdNot(@Param("username") String username, @Param("id") Long id);

    /**
     * Checks if a user with the given email exists (excluding the specified ID)
     * Used for uniqueness validation during updates
     *
     * @param email the email to check
     * @param id the ID to exclude from the check
     * @return true if another user with the same email exists
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE UPPER(u.email) = UPPER(:email) AND u.id != :id")
    boolean existsByEmailIgnoreCaseAndIdNot(@Param("email") String email, @Param("id") Long id);

    /**
     * Updates the last login timestamp for a user
     *
     * @param userId the user ID
     * @param lastLogin the last login timestamp
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLogin = :lastLogin WHERE u.id = :userId")
    void updateLastLogin(@Param("userId") Long userId, @Param("lastLogin") LocalDateTime lastLogin);

    /**
     * Counts users by role
     *
     * @param role the role to count
     * @return count of users with the specified role
     */
    long countByRole(UserRole role);

    /**
     * Finds all active users ordered by username for dropdown purposes
     *
     * @return List of active users ordered by username
     */
    @Query("SELECT u FROM User u WHERE u.active = true ORDER BY u.username ASC")
    List<User> findAllActiveOrderByUsername();
}