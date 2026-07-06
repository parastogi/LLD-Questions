package org.lld.flight.service.sort;

import org.lld.flight.dto.SortField;

import java.util.Map;

/**
 * Registry of sort strategies keyed by field. To support a new sortable
 * field: add the enum constant and register a strategy here - callers never
 * change.
 */
public class SortStrategyFactory {

    private final Map<SortField, FlightResultSortStrategy> strategies = Map.of(
            SortField.PRICE, new PriceSortStrategy(),
            SortField.DEPARTURE_TIME, new DepartureTimeSortStrategy()
    );

    public FlightResultSortStrategy get(SortField field) {
        FlightResultSortStrategy strategy = strategies.get(field);
        if (strategy == null) {
            throw new IllegalArgumentException("No sort strategy registered for field: " + field);
        }
        return strategy;
    }
}
