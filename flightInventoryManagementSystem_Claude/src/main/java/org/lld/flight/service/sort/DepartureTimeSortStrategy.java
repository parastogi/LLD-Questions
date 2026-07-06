package org.lld.flight.service.sort;

import org.lld.flight.dto.FlightSearchResult;

import java.util.Comparator;

public class DepartureTimeSortStrategy implements FlightResultSortStrategy {
    @Override
    public Comparator<FlightSearchResult> comparator() {
        return Comparator.comparingDouble(FlightSearchResult::departTime);
    }
}
