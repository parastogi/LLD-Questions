package org.lld.flight.exception;

import java.util.List;

public class SeatUnavailableException extends FlightInventoryException {
    public SeatUnavailableException(List<String> unavailableSeats) {
        super("Seat(s) not available or invalid: " + unavailableSeats);
    }
}
