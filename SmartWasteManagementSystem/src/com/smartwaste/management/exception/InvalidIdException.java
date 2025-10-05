package com.smartwaste.management.exception;

/**
 * Thrown when an ID (Bin ID, Truck ID, etc.) does not match the required format.
 */
public class InvalidIdException extends RuntimeException {

    public InvalidIdException() {
        super();
    }

    public InvalidIdException(String message) {
        super(message);
    }

    public InvalidIdException(String message, Throwable cause) {
        super(message, cause);
    }

    public InvalidIdException(Throwable cause) {
        super(cause);
    }
}
