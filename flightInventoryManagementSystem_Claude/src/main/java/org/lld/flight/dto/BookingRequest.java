package org.lld.flight.dto;

import java.util.List;

public record BookingRequest(
        String userId,
        String from,
        String to,
        String flightNumber,
        String airline,
        int departDate,
        String fareId,
        List<String> seatNumbers
) {
}
