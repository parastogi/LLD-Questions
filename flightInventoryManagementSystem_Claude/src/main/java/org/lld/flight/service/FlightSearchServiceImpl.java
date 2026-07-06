package org.lld.flight.service;

import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.dto.SortField;
import org.lld.flight.dto.SortOrder;
import org.lld.flight.model.FareType;
import org.lld.flight.model.Flight;
import org.lld.flight.repository.FlightRepository;
import org.lld.flight.service.sort.SortStrategyFactory;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class FlightSearchServiceImpl implements FlightSearchService {

    private final FlightRepository flightRepository;
    private final SortStrategyFactory sortStrategyFactory;

    public FlightSearchServiceImpl(FlightRepository flightRepository, SortStrategyFactory sortStrategyFactory) {
        this.flightRepository = flightRepository;
        this.sortStrategyFactory = sortStrategyFactory;
    }

    @Override
    public List<FlightSearchResult> search(String from, String to, int departDate, int paxCount) {
        return flightRepository.findByRoute(from, to, departDate).stream()
                .flatMap(flight -> matchingFareResults(flight, paxCount))
                .toList();
    }

    @Override
    public List<FlightSearchResult> searchByPreferredAirline(String from, String to, int departDate, int paxCount,
                                                               String preferredAirline, SortField sortField, SortOrder sortOrder) {
        Comparator<FlightSearchResult> comparator = sortStrategyFactory.get(sortField).comparator();
        if (sortOrder == SortOrder.DESC) {
            comparator = comparator.reversed();
        }

        return flightRepository.findByRoute(from, to, departDate).stream()
                .filter(flight -> flight.getAirline().equalsIgnoreCase(preferredAirline))
                .flatMap(flight -> matchingFareResults(flight, paxCount))
                .sorted(comparator)
                .toList();
    }

    private Stream<FlightSearchResult> matchingFareResults(Flight flight, int paxCount) {
        return flight.getFareTypes().stream()
                .filter(fareType -> fareType.getAvailableSeatCount() >= paxCount)
                .map(fareType -> toResult(flight, fareType));
    }

    private FlightSearchResult toResult(Flight flight, FareType fareType) {
        return new FlightSearchResult(
                flight.getFlightNumber(),
                flight.getAirline(),
                flight.getFrom(),
                flight.getTo(),
                flight.getDepartDate(),
                flight.getDepartTime(),
                fareType.getPrice(),
                fareType.getFareId(),
                fareType.getAvailableSeatNumbers()
        );
    }
}
