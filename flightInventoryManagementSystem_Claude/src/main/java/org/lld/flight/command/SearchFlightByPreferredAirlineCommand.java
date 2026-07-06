package org.lld.flight.command;

import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.dto.SortField;
import org.lld.flight.dto.SortOrder;
import org.lld.flight.service.FlightSearchService;

import java.util.List;

/**
 * SearchFlight from to departDate paxCount preferredAirline sortBy sortType
 * Output per result: <flightNumber, airline, from, to, departDate, departTime, price, seats>
 */
public class SearchFlightByPreferredAirlineCommand implements Command {

    private final String from;
    private final String to;
    private final int departDate;
    private final int paxCount;
    private final String preferredAirline;
    private final SortField sortField;
    private final SortOrder sortOrder;
    private final FlightSearchService flightSearchService;

    public SearchFlightByPreferredAirlineCommand(String[] args, FlightSearchService flightSearchService) {
        this.from = args[0];
        this.to = args[1];
        this.departDate = Integer.parseInt(args[2]);
        this.paxCount = Integer.parseInt(args[3]);
        this.preferredAirline = args[4];
        this.sortField = SortField.valueOf(normalize(args[5]));
        this.sortOrder = SortOrder.valueOf(args[6].toUpperCase());
        this.flightSearchService = flightSearchService;
    }

    private static String normalize(String rawSortBy) {
        return rawSortBy.trim().toUpperCase().replace(' ', '_');
    }

    @Override
    public void execute() {
        List<FlightSearchResult> results = flightSearchService.searchByPreferredAirline(
                from, to, departDate, paxCount, preferredAirline, sortField, sortOrder);
        if (results.isEmpty()) {
            System.out.println("No flights found for " + from + " -> " + to + " on day " + departDate
                    + " with airline " + preferredAirline);
            return;
        }
        for (FlightSearchResult r : results) {
            System.out.printf("<%s, %s, %s, %s, %d, %s, %s, %s>%n",
                    r.flightNumber(), r.airline(), r.from(), r.to(), r.departDate(),
                    r.departTime(), r.price(), r.seats());
        }
    }
}
