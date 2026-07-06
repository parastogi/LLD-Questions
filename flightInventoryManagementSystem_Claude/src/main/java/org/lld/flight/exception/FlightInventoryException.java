package org.lld.flight.exception;

/**
 * Base type for all business-rule failures in this system. Unchecked, since
 * these represent expected domain outcomes (not found, unavailable,
 * insufficient funds) that command handlers catch and report as a message
 * rather than a crash.
 */
public class FlightInventoryException extends RuntimeException {
    public FlightInventoryException(String message) {
        super(message);
    }
}
