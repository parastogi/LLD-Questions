package org.lld.flight.dto;

/**
 * Fields a search result can be sorted by. Adding a new sortable field means
 * adding a new enum constant plus a matching strategy registration in
 * SortStrategyFactory - existing strategies are untouched.
 */
public enum SortField {
    PRICE,
    DEPARTURE_TIME
}
