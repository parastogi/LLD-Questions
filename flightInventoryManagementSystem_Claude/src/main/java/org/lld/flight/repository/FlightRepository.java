package org.lld.flight.repository;

import org.lld.flight.model.Flight;

import java.util.List;
import java.util.Optional;

public interface FlightRepository {

    /**
     * Registers a new flight instance. To add another fare type to a flight
     * that is already stored, fetch it via {@link #findByKey} and call
     * {@code Flight.addFareType} directly - this only handles first
     * registration.
     */
    void save(Flight flight);

    Optional<Flight> findByKey(String flightNumber, String airline, int departDate);

    List<Flight> findByRoute(String from, String to, int departDate);
}
