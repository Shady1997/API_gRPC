package org.example.grpc.mapper;

import org.example.grpc.entity.UserEntity;
// Protocol Buffer imports - using fully qualified names for User to avoid conflicts
import org.example.grpc.proto.CreateUserRequest;
import org.example.grpc.proto.UpdateUserRequest;
import org.example.grpc.proto.UserResponse;
import org.example.grpc.proto.DeleteUserResponse;
import org.example.grpc.proto.ListUsersResponse;
// NOTE: NOT importing User class to avoid Spring Security conflicts

import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class to convert between UserEntity (JPA) and User (Protocol Buffer)
 * Uses fully qualified names for Proto User class to avoid Spring Security conflicts
 */
@Component
public class UserMapper {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    /**
     * Convert UserEntity to Protocol Buffer User message
     * @param entity the JPA entity
     * @return Protocol Buffer User message
     */
    public org.example.grpc.proto.User entityToProto(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        org.example.grpc.proto.User.Builder userBuilder = org.example.grpc.proto.User.newBuilder()
                .setId(entity.getId())
                .setFirstName(entity.getFirstName() != null ? entity.getFirstName() : "")
                .setLastName(entity.getLastName() != null ? entity.getLastName() : "")
                .setEmail(entity.getEmail() != null ? entity.getEmail() : "");

        // Handle optional fields
        if (entity.getPhone() != null) {
            userBuilder.setPhone(entity.getPhone());
        }

        if (entity.getAge() != null) {
            userBuilder.setAge(entity.getAge());
        }

        if (entity.getCreatedAt() != null) {
            userBuilder.setCreatedAt(entity.getCreatedAt().format(DATE_TIME_FORMATTER));
        }

        if (entity.getUpdatedAt() != null) {
            userBuilder.setUpdatedAt(entity.getUpdatedAt().format(DATE_TIME_FORMATTER));
        }

        return userBuilder.build();
    }

    /**
     * Convert CreateUserRequest to UserEntity
     * @param request the gRPC create request
     * @return JPA entity
     */
    public UserEntity createRequestToEntity(CreateUserRequest request) {
        if (request == null) {
            return null;
        }

        UserEntity entity = new UserEntity();
        entity.setFirstName(request.getFirstName());
        entity.setLastName(request.getLastName());
        entity.setEmail(request.getEmail());

        // Handle optional fields
        // For strings, check if not empty
        if (!request.getPhone().isEmpty()) {
            entity.setPhone(request.getPhone());
        }

        // For integers, check if greater than 0 (since 0 is the default value)
        if (request.getAge() > 0) {
            entity.setAge(request.getAge());
        }

        return entity;
    }

    /**
     * Update UserEntity with data from UpdateUserRequest
     * @param entity the existing entity to update
     * @param request the gRPC update request
     */
    public void updateEntityFromRequest(UserEntity entity, UpdateUserRequest request) {
        if (entity == null || request == null) {
            return;
        }

        // Update required fields - only if they're not empty
        if (!request.getFirstName().isEmpty()) {
            entity.setFirstName(request.getFirstName());
        }

        if (!request.getLastName().isEmpty()) {
            entity.setLastName(request.getLastName());
        }

        if (!request.getEmail().isEmpty()) {
            entity.setEmail(request.getEmail());
        }

        // Handle optional fields
        // For phone: if empty string is sent, set to null; otherwise update
        if (request.getPhone().isEmpty()) {
            entity.setPhone(null);
        } else {
            entity.setPhone(request.getPhone());
        }

        // For age: if 0 is sent, set to null; otherwise update
        // Note: This means you cannot set age to 0. If you need to support age 0,
        // consider using wrapper types in your proto or a special value like -1 to indicate "unset"
        if (request.getAge() == 0) {
            entity.setAge(null);
        } else {
            entity.setAge(request.getAge());
        }
    }

    /**
     * Convert list of UserEntity to list of Protocol Buffer User messages
     * @param entities list of JPA entities
     * @return list of Protocol Buffer User messages
     */
    public List<org.example.grpc.proto.User> entitiesToProtos(List<UserEntity> entities) {
        if (entities == null) {
            return List.of();
        }

        return entities.stream()
                .map(this::entityToProto)
                .collect(Collectors.toList());
    }

    /**
     * Create a successful UserResponse
     * @param user the user data
     * @param message success message
     * @return UserResponse with success=true
     */
    public UserResponse createSuccessResponse(org.example.grpc.proto.User user, String message) {
        return UserResponse.newBuilder()
                .setUser(user)
                .setMessage(message)
                .setSuccess(true)
                .build();
    }

    /**
     * Create an error UserResponse
     * @param message error message
     * @return UserResponse with success=false
     */
    public UserResponse createErrorResponse(String message) {
        return UserResponse.newBuilder()
                .setMessage(message)
                .setSuccess(false)
                .build();
    }

    /**
     * Create a successful DeleteUserResponse
     * @param message success message
     * @return DeleteUserResponse with success=true
     */
    public DeleteUserResponse createDeleteSuccessResponse(String message) {
        return DeleteUserResponse.newBuilder()
                .setMessage(message)
                .setSuccess(true)
                .build();
    }

    /**
     * Create an error DeleteUserResponse
     * @param message error message
     * @return DeleteUserResponse with success=false
     */
    public DeleteUserResponse createDeleteErrorResponse(String message) {
        return DeleteUserResponse.newBuilder()
                .setMessage(message)
                .setSuccess(false)
                .build();
    }

    /**
     * Create a successful ListUsersResponse
     * @param users list of users
     * @param totalCount total number of users
     * @param page current page number
     * @param size page size
     * @param message success message
     * @return ListUsersResponse with success=true
     */
    public ListUsersResponse createListSuccessResponse(List<org.example.grpc.proto.User> users, int totalCount,
                                                       int page, int size, String message) {
        return ListUsersResponse.newBuilder()
                .addAllUsers(users)
                .setTotalCount(totalCount)
                .setPage(page)
                .setSize(size)
                .setSuccess(true)
                .setMessage(message)
                .build();
    }

    /**
     * Create an error ListUsersResponse
     * @param message error message
     * @return ListUsersResponse with success=false
     */
    public ListUsersResponse createListErrorResponse(String message) {
        return ListUsersResponse.newBuilder()
                .setSuccess(false)
                .setMessage(message)
                .build();
    }
}