package org.lld.flight.exception;

public class FareTypeNotFoundException extends FlightInventoryException {
    public FareTypeNotFoundException(String fareId, String flightNumber) {
        super("Fare type " + fareId + " not found on flight " + flightNumber);
    }
}
