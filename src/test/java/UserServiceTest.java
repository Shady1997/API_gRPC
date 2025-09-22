import org.example.grpc.entity.UserEntity;
import org.example.grpc.mapper.UserMapper;
import org.example.grpc.proto.*;
import org.example.grpc.repository.UserRepository;
import org.example.grpc.service.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private UserEntity testUserEntity;
    private User testUser;
    private CreateUserRequest createRequest;
    private UpdateUserRequest updateRequest;
    private GetUserRequest getRequest;
    private DeleteUserRequest deleteRequest;
    private ListUsersRequest listRequest;
    private SearchUsersRequest searchRequest;

    @BeforeEach
    void setUp() {
        // Set up test data
        testUserEntity = new UserEntity();
        testUserEntity.setId(1L);
        testUserEntity.setFirstName("John");
        testUserEntity.setLastName("Doe");
        testUserEntity.setEmail("john.doe@example.com");
        testUserEntity.setPhone("+1-555-0123");
        testUserEntity.setAge(30);
        testUserEntity.setCreatedAt(LocalDateTime.now());
        testUserEntity.setUpdatedAt(LocalDateTime.now());

        testUser = User.newBuilder()
                .setId(1L)
                .setFirstName("John")
                .setLastName("Doe")
                .setEmail("john.doe@example.com")
                .setPhone("+1-555-0123")
                .setAge(30)
                .setCreatedAt("2023-01-01T10:00:00")
                .setUpdatedAt("2023-01-01T10:00:00")
                .build();

        createRequest = CreateUserRequest.newBuilder()
                .setFirstName("John")
                .setLastName("Doe")
                .setEmail("john.doe@example.com")
                .setPhone("+1-555-0123")
                .setAge(30)
                .build();

        updateRequest = UpdateUserRequest.newBuilder()
                .setId(1L)
                .setFirstName("John")
                .setLastName("Smith")
                .setEmail("john.smith@example.com")
                .setPhone("+1-555-0124")
                .setAge(31)
                .build();

        getRequest = GetUserRequest.newBuilder()
                .setId(1L)
                .build();

        deleteRequest = DeleteUserRequest.newBuilder()
                .setId(1L)
                .build();

        listRequest = ListUsersRequest.newBuilder()
                .setPage(0)
                .setSize(10)
                .build();

        searchRequest = SearchUsersRequest.newBuilder()
                .setQuery("john")
                .setPage(0)
                .setSize(10)
                .build();
    }

    @Test
    void testCreateUser_Success() {
        // Arrange
        when(userRepository.existsByEmail(createRequest.getEmail())).thenReturn(false);
        when(userMapper.createRequestToEntity(createRequest)).thenReturn(testUserEntity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUserEntity);
        when(userMapper.entityToProto(testUserEntity)).thenReturn(testUser);
        when(userMapper.createSuccessResponse(testUser, "User created successfully"))
                .thenReturn(UserResponse.newBuilder()
                        .setUser(testUser)
                        .setMessage("User created successfully")
                        .setSuccess(true)
                        .build());

        // Act
        UserResponse response = userService.createUser(createRequest);

        // Assert
        assertTrue(response.getSuccess());
        assertEquals("User created successfully", response.getMessage());
        assertEquals(testUser, response.getUser());
        verify(userRepository).existsByEmail(createRequest.getEmail());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void testCreateUser_EmailAlreadyExists() {
        // Arrange
        when(userRepository.existsByEmail(createRequest.getEmail())).thenReturn(true);
        when(userMapper.createErrorResponse(anyString()))
                .thenReturn(UserResponse.newBuilder()
                        .setMessage("User with email john.doe@example.com already exists")
                        .setSuccess(false)
                        .build());

        // Act
        UserResponse response = userService.createUser(createRequest);

        // Assert
        assertFalse(response.getSuccess());
        assertTrue(response.getMessage().contains("already exists"));
        verify(userRepository).existsByEmail(createRequest.getEmail());
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void testGetUser_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUserEntity));
        when(userMapper.entityToProto(testUserEntity)).thenReturn(testUser);
        when(userMapper.createSuccessResponse(testUser, "User retrieved successfully"))
                .thenReturn(UserResponse.newBuilder()
                        .setUser(testUser)
                        .setMessage("User retrieved successfully")
                        .setSuccess(true)
                        .build());

        // Act
        UserResponse response = userService.getUser(getRequest);

        // Assert
        assertTrue(response.getSuccess());
        assertEquals("User retrieved successfully", response.getMessage());
        assertEquals(testUser, response.getUser());
        verify(userRepository).findById(1L);
    }

    @Test
    void testGetUser_NotFound() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        when(userMapper.createErrorResponse(anyString()))
                .thenReturn(UserResponse.newBuilder()
                        .setMessage("User not found with ID: 1")
                        .setSuccess(false)
                        .build());

        // Act
        UserResponse response = userService.getUser(getRequest);

        // Assert
        assertFalse(response.getSuccess());
        assertTrue(response.getMessage().contains("not found"));
        verify(userRepository).findById(1L);
    }

    @Test
    void testUpdateUser_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUserEntity));
        when(userRepository.existsByEmailAndIdNot(updateRequest.getEmail(), 1L)).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenReturn(testUserEntity);
        when(userMapper.entityToProto(testUserEntity)).thenReturn(testUser);
        when(userMapper.createSuccessResponse(testUser, "User updated successfully"))
                .thenReturn(UserResponse.newBuilder()
                        .setUser(testUser)
                        .setMessage("User updated successfully")
                        .setSuccess(true)
                        .build());

        // Act
        UserResponse response = userService.updateUser(updateRequest);

        // Assert
        assertTrue(response.getSuccess());
        assertEquals("User updated successfully", response.getMessage());
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(UserEntity.class));
        verify(userMapper).updateEntityFromRequest(testUserEntity, updateRequest);
    }

    @Test
    void testUpdateUser_NotFound() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        when(userMapper.createErrorResponse(anyString()))
                .thenReturn(UserResponse.newBuilder()
                        .setMessage("User not found with ID: 1")
                        .setSuccess(false)
                        .build());

        // Act
        UserResponse response = userService.updateUser(updateRequest);

        // Assert
        assertFalse(response.getSuccess());
        assertTrue(response.getMessage().contains("not found"));
        verify(userRepository).findById(1L);
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void testDeleteUser_Success() {
        // Arrange
        when(userRepository.existsById(1L)).thenReturn(true);
        when(userMapper.createDeleteSuccessResponse("User deleted successfully"))
                .thenReturn(DeleteUserResponse.newBuilder()
                        .setMessage("User deleted successfully")
                        .setSuccess(true)
                        .build());

        // Act
        DeleteUserResponse response = userService.deleteUser(deleteRequest);

        // Assert
        assertTrue(response.getSuccess());
        assertEquals("User deleted successfully", response.getMessage());
        verify(userRepository).existsById(1L);
        verify(userRepository).deleteById(1L);
    }

    @Test
    void testDeleteUser_NotFound() {
        // Arrange
        when(userRepository.existsById(1L)).thenReturn(false);
        when(userMapper.createDeleteErrorResponse(anyString()))
                .thenReturn(DeleteUserResponse.newBuilder()
                        .setMessage("User not found with ID: 1")
                        .setSuccess(false)
                        .build());

        // Act
        DeleteUserResponse response = userService.deleteUser(deleteRequest);

        // Assert
        assertFalse(response.getSuccess());
        assertTrue(response.getMessage().contains("not found"));
        verify(userRepository).existsById(1L);
        verify(userRepository, never()).deleteById(1L);
    }

    @Test
    void testListUsers_Success() {
        // Arrange
        List<UserEntity> userEntities = Arrays.asList(testUserEntity);
        List<User> users = Arrays.asList(testUser);
        Page<UserEntity> userPage = new PageImpl<>(userEntities, PageRequest.of(0, 10), 1);

        when(userRepository.findAll(any(Pageable.class))).thenReturn(userPage);
        when(userMapper.entitiesToProtos(userEntities)).thenReturn(users);
        when(userMapper.createListSuccessResponse(users, 1, 0, 10, "Users retrieved successfully"))
                .thenReturn(ListUsersResponse.newBuilder()
                        .addAllUsers(users)
                        .setTotalCount(1)
                        .setPage(0)
                        .setSize(10)
                        .setSuccess(true)
                        .setMessage("Users retrieved successfully")
                        .build());

        // Act
        ListUsersResponse response = userService.listUsers(listRequest);

        // Assert
        assertTrue(response.getSuccess());
        assertEquals(1, response.getTotalCount());
        assertEquals(1, response.getUsersCount());
        verify(userRepository).findAll(any(Pageable.class));
    }

    @Test
    void testSearchUsers_Success() {
        // Arrange
        List<UserEntity> userEntities = Arrays.asList(testUserEntity);
        List<User> users = Arrays.asList(testUser);
        Page<UserEntity> userPage = new PageImpl<>(userEntities, PageRequest.of(0, 10), 1);

        when(userRepository.findByNameContainingIgnoreCase(eq("john"), any(Pageable.class)))
                .thenReturn(userPage);
        when(userMapper.entitiesToProtos(userEntities)).thenReturn(users);
        when(userMapper.createListSuccessResponse(users, 1, 0, 10, "Search completed successfully"))
                .thenReturn(ListUsersResponse.newBuilder()
                        .addAllUsers(users)
                        .setTotalCount(1)
                        .setPage(0)
                        .setSize(10)
                        .setSuccess(true)
                        .setMessage("Search completed successfully")
                        .build());

        // Act
        ListUsersResponse response = userService.searchUsers(searchRequest);

        // Assert
        assertTrue(response.getSuccess());
        assertEquals(1, response.getTotalCount());
        assertEquals(1, response.getUsersCount());
        verify(userRepository).findByNameContainingIgnoreCase(eq("john"), any(Pageable.class));
    }

    @Test
    void testSearchUsers_EmptyQuery() {
        // Arrange
        SearchUsersRequest emptyQueryRequest = SearchUsersRequest.newBuilder()
                .setQuery("")
                .setPage(0)
                .setSize(10)
                .build();

        when(userMapper.createListErrorResponse("Search query cannot be empty"))
                .thenReturn(ListUsersResponse.newBuilder()
                        .setSuccess(false)
                        .setMessage("Search query cannot be empty")
                        .build());

        // Act
        ListUsersResponse response = userService.searchUsers(emptyQueryRequest);

        // Assert
        assertFalse(response.getSuccess());
        assertTrue(response.getMessage().contains("cannot be empty"));
        verify(userRepository, never()).findByNameContainingIgnoreCase(anyString(), any(Pageable.class));
    }
}