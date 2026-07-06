package org.lld.flight.repository;

import org.lld.flight.model.Flight;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class FlightRepositoryImpl implements FlightRepository {
    private final Map<String, Flight> flightById;

    public FlightRepositoryImpl(Map<String, Flight> flightById) {
        this.flightById = flightById;
    }

    @Override
    public void save(Flight flight) {
        flightById.put(flight.getNo(), flight);
    }

    @Override
    public Optional<Flight> findByKey(String flightNumber, String airline, int departDate) {
        return Optional.empty();
    }

    @Override
    public List<Flight> getFlightsByFromToAndDate(String from, String to, int departDate) {
        return
    }
}
