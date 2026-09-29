package com.referenceservice.mapper;

import com.referenceservice.dto.request.UserRequest;
import com.referenceservice.dto.response.UserResponse;
import com.referenceservice.entity.User;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for User entity and DTOs.
 * Follows reference-service mapping patterns with proper field handling.
 *
 * @author Lead Systems Architect
 * @version 1.0
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE
)
public interface UserMapper {

    /**
     * Maps User entity to UserResponse DTO
     * Excludes password for security
     */
    @Mapping(target = "isSuperAdmin", expression = "java(user.getRole() == com.referenceservice.entity.enums.UserRole.SUPER_ADMIN)")
    UserResponse toResponse(User user);

    /**
     * Maps list of User entities to list of UserResponse DTOs
     */
    List<UserResponse> toResponse(List<User> users);

    /**
     * Maps UserRequest DTO to User entity for creation
     * Ignores system-managed fields
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    User toEntity(UserRequest request);

    /**
     * Updates existing User entity with UserRequest data
     * Ignores system-managed fields and null password
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastLogin", ignore = true)
    @Mapping(target = "password", ignore = true)
    void updateEntity(UserRequest request, @MappingTarget User user);

    /**
     * Maps User entity to UserRequest DTO (for editing)
     * Excludes password for security
     */
    @Mapping(target = "password", ignore = true)
    UserRequest toRequest(User user);
}