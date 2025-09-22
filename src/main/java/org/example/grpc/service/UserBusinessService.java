package org.example.grpc.service;

import org.example.grpc.proto.*;

/**
 * Business service interface for User operations
 * Defines the contract for user-related business logic
 */
public interface UserBusinessService {

    /**
     * Create a new user
     *
     * @param request the create user request
     * @return user response with created user data
     */
    UserResponse createUser(CreateUserRequest request);

    /**
     * Get user by ID
     *
     * @param request the get user request with user ID
     * @return user response with user data
     */
    UserResponse getUser(GetUserRequest request);

    /**
     * Update existing user
     *
     * @param request the update user request with user ID and new data
     * @return user response with updated user data
     */
    UserResponse updateUser(UpdateUserRequest request);

    /**
     * Delete user by ID
     *
     * @param request the delete user request with user ID
     * @return delete user response with status
     */
    DeleteUserResponse deleteUser(DeleteUserRequest request);

    /**
     * List all users with pagination
     *
     * @param request the list users request with pagination parameters
     * @return list users response with user data and pagination info
     */
    ListUsersResponse listUsers(ListUsersRequest request);

    /**
     * Search users by name
     *
     * @param request the search users request with search query and pagination
     * @return list users response with matching users
     */
    ListUsersResponse searchUsers(SearchUsersRequest request);
}