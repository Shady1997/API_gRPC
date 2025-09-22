// InvalidUserDataException.java
package org.example.grpc.exception;

/**
 * Exception thrown when user data is invalid
 */
public class InvalidUserDataException extends RuntimeException {

    public InvalidUserDataException(String message) {
        super(message);
    }

    public InvalidUserDataException(String message, Throwable cause) {
        super(message, cause);
    }
}