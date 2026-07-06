package org.lld.flight.service.validation;

import org.lld.flight.exception.SeatUnavailableException;
import org.lld.flight.model.FareType;

import java.util.ArrayList;
import java.util.List;

public class SeatAvailabilityValidator implements BookingValidator {

    @Override
    public void validate(BookingContext context) {
        FareType fareType = context.fareType();
        List<String> unavailable = new ArrayList<>();
        for (String seatNumber : context.seatNumbers()) {
            if (!fareType.isSeatAvailable(seatNumber)) {
                unavailable.add(seatNumber);
            }
        }
        if (!unavailable.isEmpty()) {
            throw new SeatUnavailableException(unavailable);
        }
    }
}
