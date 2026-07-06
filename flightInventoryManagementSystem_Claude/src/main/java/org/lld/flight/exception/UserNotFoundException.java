package org.lld.flight.exception;

public class UserNotFoundException extends FlightInventoryException {
    public UserNotFoundException(String userId) {
        super("User not found: " + userId);
    }
}
