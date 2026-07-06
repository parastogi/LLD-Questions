package org.lld.flight.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A single flight instance (one flight number, one airline, one departure
 * date) that can carry several fare types, each with its own price and seat
 * inventory.
 */
public class Flight {

    private final String flightNumber;
    private final String airline;
    private final String from;
    private final String to;
    private final int departDate;
    private final double departTime;
    private final double arrivalTime;
    private final Map<String, FareType> fareTypes = new LinkedHashMap<>();

    public Flight(String flightNumber, String airline, String from, String to,
                  int departDate, double departTime, double arrivalTime) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.from = from;
        this.to = to;
        this.departDate = departDate;
        this.departTime = departTime;
        this.arrivalTime = arrivalTime;
    }

    public void addFareType(FareType fareType) {
        fareTypes.put(fareType.getFareId(), fareType);
    }

    public Optional<FareType> getFareType(String fareId) {
        return Optional.ofNullable(fareTypes.get(fareId));
    }

    public Collection<FareType> getFareTypes() {
        return fareTypes.values();
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getAirline() {
        return airline;
    }

    public String getFrom() {
        return from;
    }

    public String getTo() {
        return to;
    }

    public int getDepartDate() {
        return departDate;
    }

    public double getDepartTime() {
        return departTime;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }
}
