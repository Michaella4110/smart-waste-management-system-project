package com.smartwaste.management.exception;

/**
 * Thrown when data provided by the user is invalid,
 * such as empty text, invalid characters, too long fields, or invalid numbers.
 */
public class InvalidDataException extends RuntimeException {

    public InvalidDataException() {
        super();
    }

    public InvalidDataException(String message) {
        super(message);
    }

    public InvalidDataException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidDataException(Throwable cause) {
        super(cause);
    }
}
