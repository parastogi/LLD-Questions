package org.lld.flight.command;

import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.service.FlightSearchService;

import java.util.List;

/**
 * SearchFlight from to departDate paxCount
 * Output per result: <flightNumber, airline, from, to, departDate, departTime, price, fareType, seats>
 */
public class SearchFlightCommand implements Command {

    private final String from;
    private final String to;
    private final int departDate;
    private final int paxCount;
    private final FlightSearchService flightSearchService;

    public SearchFlightCommand(String[] args, FlightSearchService flightSearchService) {
        this.from = args[0];
        this.to = args[1];
        this.departDate = Integer.parseInt(args[2]);
        this.paxCount = Integer.parseInt(args[3]);
        this.flightSearchService = flightSearchService;
    }

    @Override
    public void execute() {
        List<FlightSearchResult> results = flightSearchService.search(from, to, departDate, paxCount);
        if (results.isEmpty()) {
            System.out.println("No flights found for " + from + " -> " + to + " on day " + departDate);
            return;
        }
        for (FlightSearchResult r : results) {
            System.out.printf("<%s, %s, %s, %s, %d, %s, %s, %s, %s>%n",
                    r.flightNumber(), r.airline(), r.from(), r.to(), r.departDate(),
                    r.departTime(), r.price(), r.fareId(), r.seats());
        }
    }
}
