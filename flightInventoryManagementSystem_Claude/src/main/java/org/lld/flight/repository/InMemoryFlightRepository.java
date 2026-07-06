package org.lld.flight.repository;

import org.lld.flight.model.Flight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Indexes flights two ways so both booking (exact key lookup) and search
 * (route + date lookup) stay O(1) average instead of scanning every flight.
 */
public class InMemoryFlightRepository implements FlightRepository {

    private final Map<String, Flight> flightsByKey = new HashMap<>();
    private final Map<String, List<Flight>> flightsByRouteAndDate = new HashMap<>();

    @Override
    public void save(Flight flight) {
        flightsByKey.put(flightKey(flight.getFlightNumber(), flight.getAirline(), flight.getDepartDate()), flight);
        flightsByRouteAndDate
                .computeIfAbsent(routeKey(flight.getFrom(), flight.getTo(), flight.getDepartDate()), k -> new ArrayList<>())
                .add(flight);
    }

    @Override
    public Optional<Flight> findByKey(String flightNumber, String airline, int departDate) {
        return Optional.ofNullable(flightsByKey.get(flightKey(flightNumber, airline, departDate)));
    }

    @Override
    public List<Flight> findByRoute(String from, String to, int departDate) {
        return flightsByRouteAndDate.getOrDefault(routeKey(from, to, departDate), List.of());
    }

    private static String flightKey(String flightNumber, String airline, int departDate) {
        return flightNumber + "|" + airline.toUpperCase() + "|" + departDate;
    }

    private static String routeKey(String from, String to, int departDate) {
        return from.toUpperCase() + "|" + to.toUpperCase() + "|" + departDate;
    }
}
