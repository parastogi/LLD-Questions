package org.lld.flight.service.validation;

import org.lld.flight.model.FareType;
import org.lld.flight.model.Flight;
import org.lld.flight.model.User;

import java.util.List;

/**
 * Everything a validator might need to approve or reject a booking, bundled
 * so BookingValidator has a single, stable method signature even as new
 * rules need new pieces of context.
 */
public record BookingContext(User user, Flight flight, FareType fareType, List<String> seatNumbers) {
}
