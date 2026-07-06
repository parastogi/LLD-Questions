package org.lld.flight.exception;

public class FlightNotFoundException extends FlightInventoryException {
    public FlightNotFoundException(String flightNumber, String airline, int departDate) {
        super("Flight not found: " + flightNumber + "/" + airline + " on day " + departDate);
    }
}
