package org.lld.flight.exception;

public class DuplicateUserException extends FlightInventoryException {
    public DuplicateUserException(String userId) {
        super("User already exists: " + userId);
    }
}
