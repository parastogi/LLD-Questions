package org.lld.flight.service;

import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.dto.SortField;
import org.lld.flight.dto.SortOrder;

import java.util.List;

public interface FlightSearchService {

    List<FlightSearchResult> search(String from, String to, int departDate, int paxCount);

    List<FlightSearchResult> searchByPreferredAirline(String from, String to, int departDate, int paxCount,
                                                        String preferredAirline, SortField sortField, SortOrder sortOrder);
}
