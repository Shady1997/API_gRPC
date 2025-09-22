// UserAlreadyExistsException.java
package org.example.grpc.exception;

/**
 * Exception thrown when trying to create a user that already exists
 */
public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }

    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    // Static factory method for email conflicts
    public static UserAlreadyExistsException forEmail(String email) {
        return new UserAlreadyExistsException("User already exists with email: " + email);
    }
}