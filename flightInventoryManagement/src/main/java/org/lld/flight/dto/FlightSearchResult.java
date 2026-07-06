package org.lld.flight.dto;

import java.math.BigDecimal;
import java.util.List;

public record FlightSearchResult(
        String flightNumber,
        String airline,
        String from,
        String to,
        int departDate,
        double departTime,
        BigDecimal price,
        String fareId,
        List<String> seats
) {
}

