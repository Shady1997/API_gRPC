# gRPC CRUD API - User Management System

A complete, production-ready gRPC CRUD API built with Java, Spring Boot, and Protocol Buffers. This project demonstrates best practices for building scalable, high-performance microservices with gRPC.

## 🚀 Features

- **Complete CRUD Operations**: Create, Read, Update, Delete users
- **Advanced Search**: Search users by name with fuzzy matching
- **Pagination Support**: Efficient pagination for large datasets
- **Data Validation**: Comprehensive input validation and error handling
- **Database Integration**: JPA/Hibernate with H2 (development) and PostgreSQL (production)
- **Transaction Management**: ACID transactions with Spring's @Transactional
- **Exception Handling**: Global exception handling with proper gRPC status codes
- **Unit Testing**: Comprehensive test coverage with JUnit 5 and Mockito
- **Docker Support**: Multi-stage Docker builds and Docker Compose orchestration
- **Monitoring Ready**: Health checks, metrics, and observability features

## 🛠 Technology Stack

- **Java 17** - Programming language
- **Spring Boot 3.2.0** - Application framework
- **gRPC** - Remote procedure call framework
- **Protocol Buffers** - Data serialization
- **Spring Data JPA** - Data access layer
- **H2 Database** - In-memory database (development)
- **PostgreSQL** - Production database
- **Maven** - Build automation
- **Docker** - Containerization
- **JUnit 5** - Unit testing framework
- **Mockito** - Mocking framework

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker & Docker Compose (optional)
- grpcurl (for testing)

## 🚦 Quick Start

### 1. Clone the Repository

```bash
git clone https://github.com/your-username/grpc-crud-api.git
cd grpc-crud-api
```

### 2. Build the Project

```bash
mvn clean compile
```

This will generate the gRPC Java classes from the `.proto` files.

### 3. Run the Application

```bash
mvn spring-boot:run
```

The server will start on:
- **gRPC Port**: 9090
- **HTTP Port**: 8080 (for actuator endpoints)
- **H2 Console**: http://localhost:8080/h2-console

### 4. Test the API

#### Using the Test Client

```bash
mvn exec:java -Dexec.mainClass="com.example.grpc.client.GrpcClientTest"
```

#### Using grpcurl

First, install grpcurl:
```bash
# macOS
brew install grpcurl

# Linux
go install github.com/fullstorydev/grpcurl/cmd/grpcurl@latest
```

Test the service:
```bash
# List available services
grpcurl -plaintext localhost:9090 list

# Create a user
grpcurl -plaintext -d '{
  "first_name": "John",
  "last_name": "Doe", 
  "email": "john.doe@example.com",
  "phone": "+1-555-0123",
  "age": 30
}' localhost:9090 user.UserService/CreateUser

# Get a user
grpcurl -plaintext -d '{"id": 1}' localhost:9090 user.UserService/GetUser

# List users
grpcurl -plaintext -d '{"page": 0, "size": 10}' localhost:9090 user.UserService/ListUsers
```

## 🐳 Docker Deployment

### Development Environment

```bash
# Build and run with H2 database
docker build -t grpc-crud-api .
docker run -p 9090:9090 -p 8080:8080 grpc-crud-api
```

### Production Environment

```bash
# Run with PostgreSQL
docker-compose up -d

# Run with monitoring stack
docker-compose --profile monitoring up -d

# Run development tools
docker-compose --profile dev up -d
```

Access the services:
- **gRPC API**: localhost:9090
- **REST Health Check**: http://localhost:8080/actuator/health
- **pgAdmin**: http://localhost:5050 (admin@example.com / admin123)
- **Grafana**: http://localhost:3000 (admin / admin123)
- **Prometheus**: http://localhost:9000

## 📁 Project Structure

```
grpc-crud-api/
├── src/
│   ├── main/
│   │   ├── java/com/example/grpc/
│   │   │   ├── GrpcCrudApiApplication.java      # Main application class
│   │   │   ├── controller/
│   │   │   │   └── GrpcUserServiceImpl.java     # gRPC service implementation
│   │   │   ├── service/
│   │   │   │   ├── UserBusinessService.java     # Business service interface
│   │   │   │   └── UserServiceImpl.java         # Business logic implementation
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java          # JPA repository
│   │   │   ├── entity/
│   │   │   │   └── UserEntity.java              # JPA entity
│   │   │   ├── mapper/
│   │   │   │   └── UserMapper.java              # Entity-Proto mapper
│   │   │   ├── exception/
│   │   │   │   ├── UserNotFoundException.java   # Custom exceptions
│   │   │   │   ├── UserAlreadyExistsException.java
│   │   │   │   └── GlobalExceptionHandler.java  # Global error handling
│   │   │   └── client/
│   │   │       └── GrpcClientTest.java          # Test client
│   │   ├── proto/
│   │   │   └── user.proto                       # Protocol buffer definition
│   │   └── resources/
│   │       └── application.yml                  # Application configuration
│   └── test/
│       └── java/com/example/grpc/service/
│           └── UserServiceTest.java             # Unit tests
├── target/generated-sources/protobuf/           # Generated gRPC classes
├── docker-compose.yml                           # Multi-service orchestration
├── Dockerfile                                   # Container definition
├── pom.xml                                      # Maven build configuration
└── README.md                                    # Project documentation
```

## 🔧 API Reference

### User Service Methods

#### CreateUser
Creates a new user in the system.

**Request:**
```protobuf
message CreateUserRequest {
  string first_name = 1;
  string last_name = 2;
  string email = 3;
  string phone = 4;
  int32 age = 5;
}
```

**Response:**
```protobuf
message UserResponse {
  User user = 1;
  string message = 2;
  bool success = 3;
}
```

#### GetUser
Retrieves a user by ID.

**Request:**
```protobuf
message GetUserRequest {
  int64 id = 1;
}
```

#### UpdateUser
Updates an existing user.

**Request:**
```protobuf
message UpdateUserRequest {
  int64 id = 1;
  string first_name = 2;
  string last_name = 3;
  string email = 4;
  string phone = 5;
  int32 age = 6;
}
```

#### DeleteUser
Deletes a user by ID.

**Request:**
```protobuf
message DeleteUserRequest {
  int64 id = 1;
}
```

**Response:**
```protobuf
message DeleteUserResponse {
  string message = 1;
  bool success = 2;
}
```

#### ListUsers
Lists all users with pagination.

**Request:**
```protobuf
message ListUsersRequest {
  int32 page = 1;
  int32 size = 2;
}
```

**Response:**
```protobuf
message ListUsersResponse {
  repeated User users = 1;
  int32 total_count = 2;
  int32 page = 3;
  int32 size = 4;
  bool success = 5;
  string message = 6;
}
```

#### SearchUsers
Searches users by name with pagination.

**Request:**
```protobuf
message SearchUsersRequest {
  string query = 1;
  int32 page = 2;
  int32 size = 3;
}
```

### User Model
```protobuf
message User {
  int64 id = 1;
  string first_name = 2;
  string last_name = 3;
  string email = 4;
  string phone = 5;
  int32 age = 6;
  string created_at = 7;
  string updated_at = 8;
}
```

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Test Coverage Report
```bash
mvn jacoco:report
# View report: target/site/jacoco/index.html
```

### Manual Testing Examples

```bash
# Test with grpcurl
grpcurl -plaintext -d '{
  "first_name": "Alice",
  "last_name": "Johnson", 
  "email": "alice.johnson@example.com",
  "phone": "+1-555-0001",
  "age": 25
}' localhost:9090 user.UserService/CreateUser

# Update user
grpcurl -plaintext -d '{
  "id": 1,
  "first_name": "Alice",
  "last_name": "Smith",
  "email": "alice.smith@example.com",
  "age": 26
}' localhost:9090 user.UserService/UpdateUser

# Search users
grpcurl -plaintext -d '{
  "query": "Alice",
  "page": 0,
  "size": 10
}' localhost:9090 user.UserService/SearchUsers

# Delete user
grpcurl -plaintext -d '{"id": 1}' localhost:9090 user.UserService/DeleteUser
```

## 📊 Monitoring & Observability

### Health Checks
```bash
# Application health
curl http://localhost:8080/actuator/health

# Detailed health info
curl http://localhost:8080/actuator/health/db
```

### Metrics
```bash
# Application metrics
curl http://localhost:8080/actuator/metrics

# Specific metrics
curl http://localhost:8080/actuator/metrics/jvm.memory.used
```

### Database Console (H2)
- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (empty)

## 🔒 Security Considerations

### Production Checklist
- [ ] Enable TLS/SSL for gRPC communication
- [ ] Implement authentication and authorization
- [ ] Use secure database credentials
- [ ] Enable request rate limiting
- [ ] Add input sanitization
- [ ] Configure proper logging levels
- [ ] Set up monitoring and alerting

### TLS Configuration Example
```yaml
grpc:
  server:
    security:
      enabled: true
      certificate-chain: classpath:server.crt
      private-key: classpath:server.key
```

## 🚀 Performance Optimization

### Database Optimizations
- **Indexes**: Create indexes on frequently queried fields
- **Connection Pooling**: Configure HikariCP settings
- **Query Optimization**: Use JPA query hints and native queries

### gRPC Optimizations
- **Connection Reuse**: Use connection pooling in clients
- **Streaming**: Consider using streaming for large data transfers
- **Compression**: Enable gRPC compression for large payloads

### JVM Tuning
```dockerfile
ENV JAVA_OPTS="-Xms512m -Xmx1g -XX:+UseG1GC -XX:MaxGCPauseMillis=100"
```

## 📚 Additional Resources

### Protocol Buffers
- [Protocol Buffers Documentation](https://developers.google.com/protocol-buffers)
- [gRPC Java Documentation](https://grpc.io/docs/languages/java/)

### Spring Boot
- [Spring Boot gRPC Starter](https://github.com/yidongnan/grpc-spring-boot-starter)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)

### Testing Tools
- [grpcurl](https://github.com/fullstorydev/grpcurl) - Command-line gRPC client
- [BloomRPC](https://github.com/bloomrpc/bloomrpc) - GUI gRPC client

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Development Guidelines
- Follow Java code conventions
- Write unit tests for new features
- Update documentation as needed
- Use meaningful commit messages

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Support

- **Issues**: [GitHub Issues](https://github.com/your-username/grpc-crud-api/issues)
- **Discussions**: [GitHub Discussions](https://github.com/your-username/grpc-crud-api/discussions)
- **Email**: your-email@example.com

## 📊 Performance Benchmarking

### Load Testing with ghz

Install ghz (gRPC load testing tool):
```bash
go install github.com/bojand/ghz/cmd/ghz@latest
```

Basic load test:
```bash
# 1000 requests with 50 concurrent connections
ghz --insecure \
    --proto ./src/main/proto/user.proto \
    --call user.UserService.CreateUser \
    --data '{"first_name":"Load","last_name":"Test","email":"load.test@example.com","age":25}' \
    --total 1000 \
    --concurrency 50 \
    localhost:9090
```

## 🔧 Troubleshooting Guide

### Common Issues

#### 1. Port Already in Use
```bash
# Check what's using the port
lsof -i :9090  # For gRPC
lsof -i :8081  # For HTTP

# Kill the process
kill -9 <PID>
```

#### 2. Protocol Buffer Classes Not Found
```bash
# Generate proto classes
mvn clean compile

# Verify generation
ls target/generated-sources/protobuf/java/org/example/grpc/proto/
```

#### 3. gRPC Connection Issues
```bash
# Test server connectivity
grpcurl -plaintext localhost:9090 list

# Enable gRPC logging
export GRPC_VERBOSITY=debug
export GRPC_TRACE=all
```

#### 4. Database Connection Issues
- Check H2 console: http://localhost:8081/h2-console
- Verify JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`, Password: (empty)

### Debug Mode
```bash
# Run with debug logging
mvn spring-boot:run -Dspring-boot.run.arguments=--logging.level.org.example.grpc=DEBUG

# Or set in application.yml
logging:
  level:
    org.example.grpc: DEBUG
```

## 📈 Monitoring & Metrics

### Built-in Endpoints
```bash
# Health check
curl http://localhost:8081/actuator/health

# Application info
curl http://localhost:8081/actuator/info

# Metrics overview
curl http://localhost:8081/actuator/metrics

# JVM memory usage
curl http://localhost:8081/actuator/metrics/jvm.memory.used

# Database connection pool
curl http://localhost:8081/actuator/metrics/hikaricp.connections.active
```

### Custom Metrics Integration

Add Micrometer for custom metrics:
```xml
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

## 🚀 Production Deployment

### Environment-Specific Configurations

#### application-prod.yml
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/grpc_db
    username: ${DB_USER}
    password: ${DB_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

logging:
  level:
    org.example.grpc: WARN
    org.hibernate: WARN
```

#### Docker Production Build
```bash
# Build production image
docker build --target production -t grpc-crud-api:prod .

# Run with production profile
docker run -e SPRING_PROFILES_ACTIVE=prod grpc-crud-api:prod
```

### Kubernetes Deployment

```yaml
# k8s-deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: grpc-crud-api
spec:
  replicas: 3
  selector:
    matchLabels:
      app: grpc-crud-api
  template:
    metadata:
      labels:
        app: grpc-crud-api
    spec:
      containers:
      - name: grpc-crud-api
        image: grpc-crud-api:prod
        ports:
        - containerPort: 9090
        - containerPort: 8081
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
---
apiVersion: v1
kind: Service
metadata:
  name: grpc-crud-api-service
spec:
  selector:
    app: grpc-crud-api
  ports:
  - name: grpc
    port: 9090
    targetPort: 9090
  - name: http
    port: 8081
    targetPort: 8081
```

### Security Best Practices

#### Enable TLS for gRPC
```yaml
grpc:
  server:
    security:
      enabled: true
      certificate-chain: file:/path/to/cert.pem
      private-key: file:/path/to/key.pem
```

#### Add Authentication
```java
@Component
public class AuthInterceptor implements ServerInterceptor {
    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {
        
        String token = headers.get(Metadata.Key.of("authorization", Metadata.ASCII_STRING_MARSHALLER));
        
        if (!isValidToken(token)) {
            call.close(Status.UNAUTHENTICATED.withDescription("Invalid token"), headers);
            return new ServerCall.Listener<ReqT>() {};
        }
        
        return next.startCall(call, headers);
    }
}
```

## 🔄 Changelog

### v1.0.0 (Latest)
- Initial release
- Complete CRUD operations
- gRPC with Protocol Buffers
- H2 database integration
- Docker support
- Comprehensive testing guide
- Error handling and validation
- Health checks and monitoring

### Planned Features (v1.1.0)
- [ ] Authentication and authorization
- [ ] Rate limiting
- [ ] Caching with Redis
- [ ] Audit logging
- [ ] Bulk operations
- [ ] File upload support
- [ ] GraphQL integration
- [ ] Event sourcing

## 🎯 API Usage Examples

### Bulk Operations Example
```bash
# Create multiple users
for i in {1..5}; do
  grpcurl -plaintext -d "{
    \"first_name\": \"User$i\",
    \"last_name\": \"Test\",
    \"email\": \"user$i@example.com\",
    \"age\": $((20 + i))
  }" localhost:9090 user.UserService/CreateUser
done

# List all created users
grpcurl -plaintext -d '{"page": 0, "size": 10}' localhost:9090 user.UserService/ListUsers
```

### Error Handling Examples
```bash
# Test validation errors
grpcurl -plaintext -d '{
  "first_name": "",
  "last_name": "Test",
  "email": "invalid-email"
}' localhost:9090 user.UserService/CreateUser

# Test not found error
grpcurl -plaintext -d '{"id": 999}' localhost:9090 user.UserService/GetUser

# Test duplicate email error
grpcurl -plaintext -d '{
  "first_name": "Duplicate",
  "last_name": "User",
  "email": "existing@example.com"
}' localhost:9090 user.UserService/CreateUser
```

## 📚 Learning Resources

### gRPC & Protocol Buffers
- [Official gRPC Documentation](https://grpc.io/docs/)
- [Protocol Buffers Language Guide](https://developers.google.com/protocol-buffers/docs/proto3)
- [gRPC Java Tutorial](https://grpc.io/docs/languages/java/basics/)

### Spring Boot Integration
- [Spring Boot with gRPC](https://github.com/yidongnan/grpc-spring-boot-starter)
- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)

### Testing Tools
- [grpcurl GitHub](https://github.com/fullstorydev/grpcurl)
- [BloomRPC](https://github.com/bloomrpc/bloomrpc)
- [ghz Load Testing](https://github.com/bojand/ghz)

---

**Made with ❤️ using Java, Spring Boot, and gRPC**

## 🏷️ Tags
`java` `spring-boot` `grpc` `protocol-buffers` `microservices` `crud-api` `h2-database` `docker` `maven` `junit` `rest-api` `testing` Discussions](https://github.com/your-username/grpc-crud-api/discussions)
- **Email**: your-email@example.com

## 🔄 Changelog

### v1.0.0
- Initial release
- Complete CRUD operations
- Docker support
- Unit tests
- Documentation

---

**Made with ❤️ using Java, Spring Boot, and gRPC**