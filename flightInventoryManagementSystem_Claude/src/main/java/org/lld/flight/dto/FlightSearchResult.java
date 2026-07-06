    package org.lld.flight.dto;

    import java.math.BigDecimal;
    import java.util.List;

    /**
     * Read-only projection of one (flight, fareType) pair returned by search.
     * Kept independent of the domain model so services can evolve the internal
     * Flight/FareType shape without breaking callers of search.
     */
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
