package org.lld.flight.repository;

import org.lld.flight.model.Flight;

import java.util.List;
import java.util.Optional;

public interface FlightRepository {
    void save(Flight flight);
    Optional<Flight> findByKey(String flightNumber, String airline, int departDate);
    List<Flight> getFlightsByFromToAndDate(String from, String to, int departDate);
}
