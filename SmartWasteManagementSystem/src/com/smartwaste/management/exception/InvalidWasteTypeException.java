// ==============================================
// 2. InvalidWasteTypeException.java
// ==============================================
package com.smartwaste.management.exception;

/**
 * Thrown when an invalid or unsupported waste type
 * is used during bin creation or processing.
 */
public class InvalidWasteTypeException extends RuntimeException {

    public InvalidWasteTypeException(String message) {
        super(message);
    }
}
