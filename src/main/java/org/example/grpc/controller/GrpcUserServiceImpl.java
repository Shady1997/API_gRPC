package org.example.grpc.controller;

// Import the generated Protocol Buffer classes

import org.example.grpc.proto.CreateUserRequest;
import org.example.grpc.proto.UpdateUserRequest;
import org.example.grpc.proto.GetUserRequest;
import org.example.grpc.proto.DeleteUserRequest;
import org.example.grpc.proto.ListUsersRequest;
import org.example.grpc.proto.SearchUsersRequest;
import org.example.grpc.proto.UserResponse;
import org.example.grpc.proto.DeleteUserResponse;
import org.example.grpc.proto.ListUsersResponse;
import org.example.grpc.proto.UserServiceGrpc;

// Import business service
import org.example.grpc.service.UserBusinessService;

// gRPC imports
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

// Logging imports (corrected)
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * gRPC service implementation for User operations
 * This class handles gRPC requests and delegates to business service
 */
@GrpcService
public class GrpcUserServiceImpl extends UserServiceGrpc.UserServiceImplBase {

    private static final Logger logger = LoggerFactory.getLogger(GrpcUserServiceImpl.class);

    private final UserBusinessService userBusinessService;

    public GrpcUserServiceImpl(UserBusinessService userBusinessService) {
        this.userBusinessService = userBusinessService;
    }

    /**
     * Create a new user
     */
    @Override
    public void createUser(CreateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        logger.info("Received createUser request for email: {}", request.getEmail());

        try {
            UserResponse response = userBusinessService.createUser(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();

            logger.info("CreateUser request completed successfully for email: {}", request.getEmail());

        } catch (Exception e) {
            logger.error("Error in createUser for email: {}", request.getEmail(), e);
            responseObserver.onError(e);
        }
    }

    /**
     * Get user by ID
     */
    @Override
    public void getUser(GetUserRequest request, StreamObserver<UserResponse> responseObserver) {
        logger.info("Received getUser request for ID: {}", request.getId());

        try {
            UserResponse response = userBusinessService.getUser(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();

            logger.info("GetUser request completed for ID: {}", request.getId());

        } catch (Exception e) {
            logger.error("Error in getUser for ID: {}", request.getId(), e);
            responseObserver.onError(e);
        }
    }

    /**
     * Update existing user
     */
    @Override
    public void updateUser(UpdateUserRequest request, StreamObserver<UserResponse> responseObserver) {
        logger.info("Received updateUser request for ID: {}", request.getId());

        try {
            UserResponse response = userBusinessService.updateUser(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();

            logger.info("UpdateUser request completed for ID: {}", request.getId());

        } catch (Exception e) {
            logger.error("Error in updateUser for ID: {}", request.getId(), e);
            responseObserver.onError(e);
        }
    }

    /**
     * Delete user by ID
     */
    @Override
    public void deleteUser(DeleteUserRequest request, StreamObserver<DeleteUserResponse> responseObserver) {
        logger.info("Received deleteUser request for ID: {}", request.getId());

        try {
            DeleteUserResponse response = userBusinessService.deleteUser(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();

            logger.info("DeleteUser request completed for ID: {}", request.getId());

        } catch (Exception e) {
            logger.error("Error in deleteUser for ID: {}", request.getId(), e);
            responseObserver.onError(e);
        }
    }

    /**
     * List all users with pagination
     */
    @Override
    public void listUsers(ListUsersRequest request, StreamObserver<ListUsersResponse> responseObserver) {
        logger.info("Received listUsers request - page: {}, size: {}",
                request.getPage(), request.getSize());

        try {
            ListUsersResponse response = userBusinessService.listUsers(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();

            logger.info("ListUsers request completed - returned {} users",
                    response.getUsersCount());

        } catch (Exception e) {
            logger.error("Error in listUsers", e);
            responseObserver.onError(e);
        }
    }

    /**
     * Search users by name
     */
    @Override
    public void searchUsers(SearchUsersRequest request, StreamObserver<ListUsersResponse> responseObserver) {
        logger.info("Received searchUsers request with query: '{}', page: {}, size: {}",
                request.getQuery(), request.getPage(), request.getSize());

        try {
            ListUsersResponse response = userBusinessService.searchUsers(request);
            responseObserver.onNext(response);
            responseObserver.onCompleted();

            logger.info("SearchUsers request completed - found {} users for query: '{}'",
                    response.getUsersCount(), request.getQuery());

        } catch (Exception e) {
            logger.error("Error in searchUsers for query: '{}'", request.getQuery(), e);
            responseObserver.onError(e);
        }
    }
}