package org.lld.flight.service.sort;

import org.lld.flight.dto.FlightSearchResult;

import java.util.Comparator;

public class PriceSortStrategy implements FlightResultSortStrategy {
    @Override
    public Comparator<FlightSearchResult> comparator() {
        return Comparator.comparing(FlightSearchResult::price);
    }
}
