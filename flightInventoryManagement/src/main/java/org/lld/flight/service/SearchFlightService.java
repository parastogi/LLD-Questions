package org.lld.flight.service;

import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.dto.SortField;
import org.lld.flight.dto.SortOrder;
import org.lld.flight.model.Flight;

import java.util.List;

public interface SearchFlightService {
    List<FlightSearchResult> searchFlight(String from, String to, int departDate, int paxCount);
    List<FlightSearchResult> searchFlightByPreferredAirline(String form, String to, int departDate, int paxCount, String preferredAirline, SortField sortField, SortOrder sortOrder);
}
