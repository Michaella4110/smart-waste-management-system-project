// ==============================================
// 4. BinOverflowException.java
// ==============================================
package com.smartwaste.management.exception;

/**
 * Thrown when a Bin's load exceeds its capacity.
 * Typically triggered during waste collection or deposit.
 */
public class BinOverflowException extends RuntimeException {

    public BinOverflowException(String message) {
        super(message);
    }

    public BinOverflowException(double load, double capacity) {
        super("Bin overflow: attempted to add " + load +
                " units, exceeding capacity of " + capacity + ".");
    }
}
