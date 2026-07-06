package org.lld.flight.service.sort;

import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.dto.SortField;

import java.util.Map;

public class SortStrategyFactory {
    private final Map<SortField, FlightResultSortStrategy> strategies = Map.of(
            SortField.PRICE, new PriceSortStrategy(),
            SortField.DEPARTURE_TIME, new DepartureTimeSortStrategy()
    );

    public FlightResultSortStrategy getStrategy(SortField field){
        FlightResultSortStrategy strategy = strategies.get(field);
        if (strategy == null) {
            throw new IllegalArgumentException("No sort strategy resistered for this field"+field);
        }
        return strategy;
    }

}
