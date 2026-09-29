package com.referenceservice.service;

import com.referenceservice.entity.User;
import com.referenceservice.entity.enums.UserRole;
import com.referenceservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User superAdmin;

    @BeforeEach
    void setUp() {
        superAdmin = User.builder()
                .id(1L).username("root").email("root@fms.local").password("x")
                .fullName("Root").role(UserRole.SUPER_ADMIN).active(true).build();
    }

    @Test
    void superAdminIsDetectedByRoleNotUsername() {
        User impostor = User.builder().username("superadmin").role(UserRole.ADMIN).build();

        assertTrue(UserService.isSuperAdmin(superAdmin));
        assertFalse(UserService.isSuperAdmin(impostor));
    }

    @Test
    void superAdminCannotBeUpdated() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(superAdmin));
        User update = User.builder().username("root").email("r@fms.local").fullName("R")
                .role(UserRole.VIEWER).active(true).build();

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(1L, update));
        verify(userRepository, never()).save(any());
    }

    @Test
    void superAdminCannotBeDeactivated() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(superAdmin));

        assertThrows(IllegalArgumentException.class, () -> userService.deactivateUser(1L));
        verify(userRepository, never()).save(any());
    }

    @Test
    void superAdminCannotBeDeleted() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(superAdmin));

        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser(1L));
        verify(userRepository, never()).delete(any());
    }

    @Test
    void superAdminRoleCannotBeAssignedOnCreate() {
        User user = User.builder().username("mallory").email("m@fms.local").password("password1")
                .fullName("Mallory").role(UserRole.SUPER_ADMIN).build();

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(user));
        verify(userRepository, never()).save(any());
    }

    @Test
    void superAdminRoleCannotBeAssignedOnUpdate() {
        User existing = User.builder().id(2L).username("bob").email("b@fms.local").password("x")
                .fullName("Bob").role(UserRole.VIEWER).active(true).build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(existing));
        User update = User.builder().username("bob").email("b@fms.local").fullName("Bob")
                .role(UserRole.SUPER_ADMIN).active(true).build();

        assertThrows(IllegalArgumentException.class, () -> userService.updateUser(2L, update));
        verify(userRepository, never()).save(any());
    }
}
