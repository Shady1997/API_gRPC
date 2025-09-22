package org.example.grpc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main Spring Boot Application class for gRPC CRUD API
 *
 * Excludes Spring Security auto-configuration to prevent conflicts with
 * our Protocol Buffer User class.
 *
 * This application provides a complete gRPC-based CRUD API for user management
 * with the following features:
 * - Create, Read, Update, Delete users
 * - List users with pagination
 * - Search users by name
 * - JPA/Hibernate for database operations
 * - H2 in-memory database for demo purposes
 * - Comprehensive error handling
 * - Transaction management
 * - Input validation
 */
@SpringBootApplication(exclude = {
        SecurityAutoConfiguration.class,              // Excludes Spring Security
        UserDetailsServiceAutoConfiguration.class    // Excludes User details service
})
@EnableJpaRepositories
@EnableTransactionManagement
public class GrpcCrudApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrpcCrudApiApplication.class, args);
        System.out.println("==================================================");
        System.out.println("🚀 gRPC CRUD API Server Started Successfully!");
        System.out.println("==================================================");
        System.out.println("📡 gRPC Server Port: 9090");
        System.out.println("🗄️  Database: H2 (in-memory)");
        System.out.println("📊 H2 Console: http://localhost:8080/h2-console");
        System.out.println("   JDBC URL: jdbc:h2:mem:testdb");
        System.out.println("   Username: sa");
        System.out.println("   Password: (empty)");
        System.out.println("==================================================");
        System.out.println("✅ Available gRPC Services:");
        System.out.println("   - CreateUser");
        System.out.println("   - GetUser");
        System.out.println("   - UpdateUser");
        System.out.println("   - DeleteUser");
        System.out.println("   - ListUsers");
        System.out.println("   - SearchUsers");
        System.out.println("==================================================");
        System.out.println("ℹ️  Spring Security is disabled to avoid conflicts");
        System.out.println("   with Protocol Buffer User class");
        System.out.println("==================================================");
    }
}