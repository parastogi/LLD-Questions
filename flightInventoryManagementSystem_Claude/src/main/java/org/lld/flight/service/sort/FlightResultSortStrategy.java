package org.lld.flight.service.sort;

import org.lld.flight.dto.FlightSearchResult;

import java.util.Comparator;

public interface FlightResultSortStrategy {
    Comparator<FlightSearchResult> comparator();
}
