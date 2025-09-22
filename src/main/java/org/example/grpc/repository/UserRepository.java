package org.example.grpc.repository;

import org.example.grpc.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, Long> {

    /**
     * Find user by email address
     *
     * @param email the email to search for
     * @return Optional containing the user if found
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * Check if a user exists with the given email
     *
     * @param email the email to check
     * @return true if user exists, false otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Check if a user exists with the given email, excluding a specific user ID
     * This is useful for update operations to avoid conflicts with the same user
     *
     * @param email the email to check
     * @param id    the user ID to exclude from the check
     * @return true if another user exists with this email, false otherwise
     */
    boolean existsByEmailAndIdNot(String email, Long id);

    /**
     * Search users by first name or last name containing the query string (case-insensitive)
     *
     * @param query    the search query
     * @param pageable pagination information
     * @return Page of users matching the search criteria
     */
    @Query("SELECT u FROM UserEntity u WHERE " +
            "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(CONCAT(u.firstName, ' ', u.lastName)) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<UserEntity> findByNameContainingIgnoreCase(@Param("query") String query, Pageable pageable);

    /**
     * Find users by age range
     *
     * @param minAge   minimum age (inclusive)
     * @param maxAge   maximum age (inclusive)
     * @param pageable pagination information
     * @return Page of users within the age range
     */
    Page<UserEntity> findByAgeBetween(Integer minAge, Integer maxAge, Pageable pageable);

    /**
     * Find users by phone number
     *
     * @param phone the phone number to search for
     * @return Optional containing the user if found
     */
    Optional<UserEntity> findByPhone(String phone);

    /**
     * Count users by age greater than specified value
     *
     * @param age the age threshold
     * @return count of users older than the specified age
     */
    long countByAgeGreaterThan(Integer age);

    /**
     * Find all users ordered by creation date (newest first)
     *
     * @param pageable pagination information
     * @return Page of users ordered by creation date
     */
    Page<UserEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Advanced search combining multiple criteria
     *
     * @param firstName first name pattern (can be null)
     * @param lastName  last name pattern (can be null)
     * @param email     email pattern (can be null)
     * @param minAge    minimum age (can be null)
     * @param maxAge    maximum age (can be null)
     * @param pageable  pagination information
     * @return Page of users matching the criteria
     */
    @Query("SELECT u FROM UserEntity u WHERE " +
            "(:firstName IS NULL OR LOWER(u.firstName) LIKE LOWER(CONCAT('%', :firstName, '%'))) AND " +
            "(:lastName IS NULL OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :lastName, '%'))) AND " +
            "(:email IS NULL OR LOWER(u.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:minAge IS NULL OR u.age >= :minAge) AND " +
            "(:maxAge IS NULL OR u.age <= :maxAge)")
    Page<UserEntity> findUsersByCriteria(
            @Param("firstName") String firstName,
            @Param("lastName") String lastName,
            @Param("email") String email,
            @Param("minAge") Integer minAge,
            @Param("maxAge") Integer maxAge,
            Pageable pageable
    );
}