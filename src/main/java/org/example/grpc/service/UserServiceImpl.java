package org.example.grpc.service;

import org.example.grpc.entity.UserEntity;
import org.example.grpc.exception.UserAlreadyExistsException;
import org.example.grpc.exception.UserNotFoundException;
import org.example.grpc.mapper.UserMapper;
import org.example.grpc.repository.UserRepository;

// Protocol Buffer imports (generated classes) - EXCLUDING User to avoid conflict
import org.example.grpc.proto.CreateUserRequest;
import org.example.grpc.proto.UpdateUserRequest;
import org.example.grpc.proto.GetUserRequest;
import org.example.grpc.proto.DeleteUserRequest;
import org.example.grpc.proto.ListUsersRequest;
import org.example.grpc.proto.SearchUsersRequest;
import org.example.grpc.proto.UserResponse;
import org.example.grpc.proto.DeleteUserResponse;
import org.example.grpc.proto.ListUsersResponse;
// NOTE: NOT importing User to avoid conflict with Spring Security's User class

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service layer implementation for User operations
 * Contains business logic for CRUD operations
 */
@Service
@Transactional
public class UserServiceImpl implements UserBusinessService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    // Default pagination values
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    /**
     * Create a new user
     */
    @Override
    public UserResponse createUser(CreateUserRequest request) {
        logger.info("Creating user with email: {}", request.getEmail());

        try {
            // Validate input
            validateCreateUserRequest(request);

            // Check if user already exists
            if (userRepository.existsByEmail(request.getEmail())) {
                throw UserAlreadyExistsException.forEmail(request.getEmail());
            }

            // Convert request to entity
            UserEntity entity = userMapper.createRequestToEntity(request);

            // Save entity
            UserEntity savedEntity = userRepository.save(entity);
            logger.info("User created successfully with ID: {}", savedEntity.getId());

            // Convert to proto and return - using fully qualified name
            org.example.grpc.proto.User user = userMapper.entityToProto(savedEntity);
            return userMapper.createSuccessResponse(user, "User created successfully");

        } catch (UserAlreadyExistsException e) {
            logger.warn("User creation failed: {}", e.getMessage());
            return userMapper.createErrorResponse(e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid user data: {}", e.getMessage());
            return userMapper.createErrorResponse("Invalid user data: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error creating user", e);
            return userMapper.createErrorResponse("Failed to create user: " + e.getMessage());
        }
    }

    /**
     * Get user by ID
     */
    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(GetUserRequest request) {
        logger.info("Fetching user with ID: {}", request.getId());

        try {
            if (request.getId() <= 0) {
                return userMapper.createErrorResponse("Invalid user ID");
            }

            Optional<UserEntity> entityOpt = userRepository.findById(request.getId());

            if (entityOpt.isEmpty()) {
                logger.warn("User not found with ID: {}", request.getId());
                return userMapper.createErrorResponse("User not found with ID: " + request.getId());
            }

            // Using fully qualified name to avoid conflict
            org.example.grpc.proto.User user = userMapper.entityToProto(entityOpt.get());
            logger.info("User retrieved successfully: {}", request.getId());
            return userMapper.createSuccessResponse(user, "User retrieved successfully");

        } catch (Exception e) {
            logger.error("Error retrieving user with ID: {}", request.getId(), e);
            return userMapper.createErrorResponse("Failed to retrieve user: " + e.getMessage());
        }
    }

    /**
     * Update existing user
     */
    @Override
    public UserResponse updateUser(UpdateUserRequest request) {
        logger.info("Updating user with ID: {}", request.getId());

        try {
            if (request.getId() <= 0) {
                return userMapper.createErrorResponse("Invalid user ID");
            }

            // Check if user exists
            Optional<UserEntity> entityOpt = userRepository.findById(request.getId());
            if (entityOpt.isEmpty()) {
                throw new UserNotFoundException("User not found with ID: " + request.getId());
            }

            UserEntity entity = entityOpt.get();

            // Check email uniqueness if email is being updated
            if (!request.getEmail().isEmpty() && !request.getEmail().equals(entity.getEmail())) {
                if (userRepository.existsByEmailAndIdNot(request.getEmail(), request.getId())) {
                    return userMapper.createErrorResponse("Email already exists for another user");
                }
            }

            // Update entity
            userMapper.updateEntityFromRequest(entity, request);

            // Save updated entity
            UserEntity savedEntity = userRepository.save(entity);
            logger.info("User updated successfully: {}", savedEntity.getId());

            // Convert to proto and return - using fully qualified name
            org.example.grpc.proto.User user = userMapper.entityToProto(savedEntity);
            return userMapper.createSuccessResponse(user, "User updated successfully");

        } catch (UserNotFoundException e) {
            logger.warn("User update failed: {}", e.getMessage());
            return userMapper.createErrorResponse(e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid update data: {}", e.getMessage());
            return userMapper.createErrorResponse("Invalid update data: " + e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error updating user", e);
            return userMapper.createErrorResponse("Failed to update user: " + e.getMessage());
        }
    }

    /**
     * Delete user by ID
     */
    @Override
    public DeleteUserResponse deleteUser(DeleteUserRequest request) {
        logger.info("Deleting user with ID: {}", request.getId());

        try {
            if (request.getId() <= 0) {
                return userMapper.createDeleteErrorResponse("Invalid user ID");
            }

            // Check if user exists
            if (!userRepository.existsById(request.getId())) {
                throw new UserNotFoundException("User not found with ID: " + request.getId());
            }

            // Delete user
            userRepository.deleteById(request.getId());
            logger.info("User deleted successfully: {}", request.getId());

            return userMapper.createDeleteSuccessResponse("User deleted successfully");

        } catch (UserNotFoundException e) {
            logger.warn("User deletion failed: {}", e.getMessage());
            return userMapper.createDeleteErrorResponse(e.getMessage());
        } catch (Exception e) {
            logger.error("Unexpected error deleting user", e);
            return userMapper.createDeleteErrorResponse("Failed to delete user: " + e.getMessage());
        }
    }

    /**
     * List all users with pagination
     */
    @Override
    @Transactional(readOnly = true)
    public ListUsersResponse listUsers(ListUsersRequest request) {
        logger.info("Listing users - page: {}, size: {}", request.getPage(), request.getSize());

        try {
            // Validate and set pagination parameters
            int page = Math.max(0, request.getPage());
            int size = validatePageSize(request.getSize());

            // Create pageable with sorting by creation date (newest first)
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

            // Fetch users
            Page<UserEntity> userPage = userRepository.findAll(pageable);

            // Convert to proto - the mapper handles the fully qualified names internally
            List<org.example.grpc.proto.User> users = userMapper.entitiesToProtos(userPage.getContent());

            logger.info("Retrieved {} users out of {} total", users.size(), userPage.getTotalElements());

            return userMapper.createListSuccessResponse(
                    users,
                    (int) userPage.getTotalElements(),
                    page,
                    size,
                    "Users retrieved successfully"
            );

        } catch (Exception e) {
            logger.error("Error listing users", e);
            return userMapper.createListErrorResponse("Failed to retrieve users: " + e.getMessage());
        }
    }

    /**
     * Search users by name
     */
    @Override
    @Transactional(readOnly = true)
    public ListUsersResponse searchUsers(SearchUsersRequest request) {
        logger.info("Searching users with query: '{}', page: {}, size: {}",
                request.getQuery(), request.getPage(), request.getSize());

        try {
            if (request.getQuery().trim().isEmpty()) {
                return userMapper.createListErrorResponse("Search query cannot be empty");
            }

            // Validate and set pagination parameters
            int page = Math.max(0, request.getPage());
            int size = validatePageSize(request.getSize());

            // Create pageable
            Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

            // Search users
            Page<UserEntity> userPage = userRepository.findByNameContainingIgnoreCase(
                    request.getQuery().trim(), pageable);

            // Convert to proto - the mapper handles the fully qualified names internally
            List<org.example.grpc.proto.User> users = userMapper.entitiesToProtos(userPage.getContent());

            logger.info("Found {} users matching query '{}' out of {} total",
                    users.size(), request.getQuery(), userPage.getTotalElements());

            return userMapper.createListSuccessResponse(
                    users,
                    (int) userPage.getTotalElements(),
                    page,
                    size,
                    "Search completed successfully"
            );

        } catch (Exception e) {
            logger.error("Error searching users", e);
            return userMapper.createListErrorResponse("Failed to search users: " + e.getMessage());
        }
    }

    /**
     * Validate CreateUserRequest
     */
    private void validateCreateUserRequest(CreateUserRequest request) {
        if (request.getFirstName().trim().isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (request.getLastName().trim().isEmpty()) {
            throw new IllegalArgumentException("Last name is required");
        }
        if (request.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (!isValidEmail(request.getEmail())) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (request.getAge() < 0 || request.getAge() > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150");
        }
    }

    /**
     * Validate page size
     */
    private int validatePageSize(int requestedSize) {
        if (requestedSize <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(requestedSize, MAX_PAGE_SIZE);
    }

    /**
     * Simple email validation
     */
    private boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
}