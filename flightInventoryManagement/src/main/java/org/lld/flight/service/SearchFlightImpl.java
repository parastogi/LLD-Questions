package org.lld.flight.service;

import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.dto.SortField;
import org.lld.flight.dto.SortOrder;
import org.lld.flight.model.FareType;
import org.lld.flight.model.Flight;
import org.lld.flight.repository.FlightRepository;
import org.lld.flight.service.sort.SortStrategyFactory;

import java.util.List;
import java.util.Map;

public class SearchFlightImpl implements SearchFlightService {

    private final FlightRepository flightRepository;
    private final SortStrategyFactory sortStrategyFactory;

    public SearchFlightImpl(FlightRepository flightRepository,  SortStrategyFactory sortStrategyFactory) {
        this.flightRepository = flightRepository;
        this.sortStrategyFactory = sortStrategyFactory;
    }

    @Override
    public List<Flight> searchFlight(String from, String to, int departDate, int paxCount) {
        /*
               flight 1
                    type 1 - 2 
                    type 2 - 4
               flight 2
                    type 1 - 1
                    type 2 - 2
                    
               flight 1 - type 1 - 2 
               flight 1 - type 2 - 4
               flight 2 - type 1 - 1
               flight 2 - type 2 - 2
               
         */
        List<Flight> flights = flightRepository.getFlightsByFromToAndDate(from, to, departDate);
        flights.stream()
                .map(flight -> {
                    List<Map.Entry<String, FareType>> list = flight.getFareTypeById().entrySet().stream()
                            .filter(fareType -> !fareType.getValue().getSeats().isEmpty())
                            .toList();
                })
                

        return List.of();
    }

    @Override
    public List<FlightSearchResult> searchFlightByPreferredAirline(String form, String to, int departDate, int paxCount, String preferredAirline, SortField sortField, SortOrder sortOrder) {
        return List.of();
    }
}
