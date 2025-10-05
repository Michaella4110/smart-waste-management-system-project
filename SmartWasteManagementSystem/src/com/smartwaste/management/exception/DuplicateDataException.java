// ==============================================
// 3. DuplicateDataException.java
// ==============================================
package com.smartwaste.management.exception;

/**
 * Thrown when duplicate data (e.g., Bin ID, Truck ID, or Username)
 * is detected while inserting or registering a new entity.
 */
public class DuplicateDataException extends RuntimeException {

    public DuplicateDataException(String message) {
        super(message);
    }

    public DuplicateDataException(String entity, String id) {
        super("Duplicate " + entity + " found with ID '" + id + "'.");
    }
}
