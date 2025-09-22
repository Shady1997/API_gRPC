package org.example.grpc.client;

import org.example.grpc.proto.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.TimeUnit;

/**
 * Test client for the gRPC User Service
 * This class demonstrates how to use the gRPC API from a client application
 */
public class GrpcClientTest {

    private static final Logger logger = LoggerFactory.getLogger(GrpcClientTest.class);

    private final ManagedChannel channel;
    private final UserServiceGrpc.UserServiceBlockingStub blockingStub;

    public GrpcClientTest(String host, int port) {
        // Create a communication channel to the server
        this.channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext() // Disable TLS for development
                .build();

        // Create a blocking stub for synchronous calls
        this.blockingStub = UserServiceGrpc.newBlockingStub(channel);
    }

    public void shutdown() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }

    /**
     * Test creating a user
     */
    public void testCreateUser() {
        logger.info("=== Testing Create User ===");

        CreateUserRequest request = CreateUserRequest.newBuilder()
                .setFirstName("John")
                .setLastName("Doe")
                .setEmail("john.doe@example.com")
                .setPhone("+1-555-0123")
                .setAge(30)
                .build();

        try {
            UserResponse response = blockingStub.createUser(request);
            if (response.getSuccess()) {
                logger.info("✅ User created successfully:");
                logger.info("   ID: {}", response.getUser().getId());
                logger.info("   Name: {} {}", response.getUser().getFirstName(), response.getUser().getLastName());
                logger.info("   Email: {}", response.getUser().getEmail());
                logger.info("   Message: {}", response.getMessage());
            } else {
                logger.error("❌ Failed to create user: {}", response.getMessage());
            }
        } catch (Exception e) {
            logger.error("❌ Error creating user", e);
        }
    }

    /**
     * Test getting a user
     */
    public void testGetUser(long userId) {
        logger.info("=== Testing Get User ===");

        GetUserRequest request = GetUserRequest.newBuilder()
                .setId(userId)
                .build();

        try {
            UserResponse response = blockingStub.getUser(request);
            if (response.getSuccess()) {
                User user = response.getUser();
                logger.info("✅ User retrieved successfully:");
                logger.info("   ID: {}", user.getId());
                logger.info("   Name: {} {}", user.getFirstName(), user.getLastName());
                logger.info("   Email: {}", user.getEmail());
                logger.info("   Phone: {}", user.getPhone());
                logger.info("   Age: {}", user.getAge());
                logger.info("   Created: {}", user.getCreatedAt());
            } else {
                logger.error("❌ Failed to get user: {}", response.getMessage());
            }
        } catch (Exception e) {
            logger.error("❌ Error getting user", e);
        }
    }

    /**
     * Test updating a user
     */
    public void testUpdateUser(long userId) {
        logger.info("=== Testing Update User ===");

        UpdateUserRequest request = UpdateUserRequest.newBuilder()
                .setId(userId)
                .setFirstName("John")
                .setLastName("Smith") // Changed last name
                .setEmail("john.smith@example.com") // Changed email
                .setPhone("+1-555-0124") // Changed phone
                .setAge(31) // Changed age
                .build();

        try {
            UserResponse response = blockingStub.updateUser(request);
            if (response.getSuccess()) {
                logger.info("✅ User updated successfully:");
                logger.info("   ID: {}", response.getUser().getId());
                logger.info("   New Name: {} {}", response.getUser().getFirstName(), response.getUser().getLastName());
                logger.info("   New Email: {}", response.getUser().getEmail());
                logger.info("   Message: {}", response.getMessage());
            } else {
                logger.error("❌ Failed to update user: {}", response.getMessage());
            }
        } catch (Exception e) {
            logger.error("❌ Error updating user", e);
        }
    }

    /**
     * Test listing users
     */
    public void testListUsers() {
        logger.info("=== Testing List Users ===");

        ListUsersRequest request = ListUsersRequest.newBuilder()
                .setPage(0)
                .setSize(10)
                .build();

        try {
            ListUsersResponse response = blockingStub.listUsers(request);
            if (response.getSuccess()) {
                logger.info("✅ Users listed successfully:");
                logger.info("   Total users: {}", response.getTotalCount());
                logger.info("   Page: {}, Size: {}", response.getPage(), response.getSize());
                logger.info("   Users in this page: {}", response.getUsersCount());

                for (User user : response.getUsersList()) {
                    logger.info("     - {} {} ({})", user.getFirstName(), user.getLastName(), user.getEmail());
                }
            } else {
                logger.error("❌ Failed to list users: {}", response.getMessage());
            }
        } catch (Exception e) {
            logger.error("❌ Error listing users", e);
        }
    }

    /**
     * Test searching users
     */
    public void testSearchUsers(String query) {
        logger.info("=== Testing Search Users ===");

        SearchUsersRequest request = SearchUsersRequest.newBuilder()
                .setQuery(query)
                .setPage(0)
                .setSize(10)
                .build();

        try {
            ListUsersResponse response = blockingStub.searchUsers(request);
            if (response.getSuccess()) {
                logger.info("✅ Users searched successfully:");
                logger.info("   Query: '{}'", query);
                logger.info("   Total matches: {}", response.getTotalCount());
                logger.info("   Page: {}, Size: {}", response.getPage(), response.getSize());
                logger.info("   Users in this page: {}", response.getUsersCount());

                for (User user : response.getUsersList()) {
                    logger.info("     - {} {} ({})", user.getFirstName(), user.getLastName(), user.getEmail());
                }
            } else {
                logger.error("❌ Failed to search users: {}", response.getMessage());
            }
        } catch (Exception e) {
            logger.error("❌ Error searching users", e);
        }
    }

    /**
     * Test deleting a user
     */
    public void testDeleteUser(long userId) {
        logger.info("=== Testing Delete User ===");

        DeleteUserRequest request = DeleteUserRequest.newBuilder()
                .setId(userId)
                .build();

        try {
            DeleteUserResponse response = blockingStub.deleteUser(request);
            if (response.getSuccess()) {
                logger.info("✅ User deleted successfully: {}", response.getMessage());
            } else {
                logger.error("❌ Failed to delete user: {}", response.getMessage());
            }
        } catch (Exception e) {
            logger.error("❌ Error deleting user", e);
        }
    }

    /**
     * Create multiple test users
     */
    public void createTestUsers() {
        logger.info("=== Creating Test Users ===");

        String[][] testUsers = {
                {"Alice", "Johnson", "alice.johnson@example.com", "+1-555-0001", "25"},
                {"Bob", "Williams", "bob.williams@example.com", "+1-555-0002", "32"},
                {"Carol", "Brown", "carol.brown@example.com", "+1-555-0003", "28"},
                {"David", "Davis", "david.davis@example.com", "+1-555-0004", "35"},
                {"Eve", "Miller", "eve.miller@example.com", "+1-555-0005", "29"}
        };

        for (String[] userData : testUsers) {
            CreateUserRequest request = CreateUserRequest.newBuilder()
                    .setFirstName(userData[0])
                    .setLastName(userData[1])
                    .setEmail(userData[2])
                    .setPhone(userData[3])
                    .setAge(Integer.parseInt(userData[4]))
                    .build();

            try {
                UserResponse response = blockingStub.createUser(request);
                if (response.getSuccess()) {
                    logger.info("✅ Created user: {} {} (ID: {})",
                            userData[0], userData[1], response.getUser().getId());
                } else {
                    logger.error("❌ Failed to create user {}: {}", userData[0], response.getMessage());
                }
            } catch (Exception e) {
                logger.error("❌ Error creating user {}", userData[0], e);
            }
        }
    }

    /**
     * Run all tests in sequence
     */
    public void runAllTests() {
        logger.info("🚀 Starting gRPC Client Tests...\n");

        // Test 1: Create initial user
        testCreateUser();

        // Test 2: Get the created user
        testGetUser(1L);

        // Test 3: Update the user
        testUpdateUser(1L);

        // Test 4: Create multiple test users
        createTestUsers();

        // Test 5: List all users
        testListUsers();

        // Test 6: Search users
        testSearchUsers("john");
        testSearchUsers("alice");

        // Test 7: Delete a user
        testDeleteUser(2L);

        // Test 8: Try to get deleted user
        testGetUser(2L);

        // Test 9: List users again to see the changes
        testListUsers();

        logger.info("\n✅ All tests completed!");
    }

    /**
     * Main method to run the test client
     */
    public static void main(String[] args) {
        GrpcClientTest client = new GrpcClientTest("localhost", 9090);

        try {
            client.runAllTests();
        } catch (Exception e) {
            logger.error("❌ Test execution failed", e);
        } finally {
            try {
                client.shutdown();
            } catch (InterruptedException e) {
                logger.error("Error shutting down client", e);
            }
        }
    }
}