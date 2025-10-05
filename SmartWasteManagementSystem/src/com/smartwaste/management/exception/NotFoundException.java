// ==============================================
// 1. NotFoundException.java
// ==============================================
package com.smartwaste.management.exception;

/**
 * Thrown when a requested entity (like Bin, Truck, or User)
 * cannot be found in the system storage.
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    public NotFoundException(String entity, String id) {
        super(entity + " with ID '" + id + "' not found.");
    }
}
