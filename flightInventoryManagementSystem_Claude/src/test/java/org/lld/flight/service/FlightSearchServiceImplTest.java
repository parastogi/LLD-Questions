package org.lld.flight.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lld.flight.dto.FlightSearchResult;
import org.lld.flight.dto.SortField;
import org.lld.flight.dto.SortOrder;
import org.lld.flight.model.FareType;
import org.lld.flight.model.Flight;
import org.lld.flight.repository.FlightRepository;
import org.lld.flight.repository.InMemoryFlightRepository;
import org.lld.flight.service.sort.SortStrategyFactory;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightSearchServiceImplTest {

    private FlightSearchService searchService;

    @BeforeEach
    void setUp() {
        FlightRepository flightRepository = new InMemoryFlightRepository();

        Flight lowCapacity = new Flight("100", "6E", "DEL", "BLR", 2, 10, 12);
        lowCapacity.addFareType(new FareType("F1", new BigDecimal("2000"), List.of("1a", "1b")));
        flightRepository.save(lowCapacity);

        Flight highCapacity = new Flight("200", "AI", "DEL", "BLR", 2, 8, 11);
        highCapacity.addFareType(new FareType("F1", new BigDecimal("3500"), List.of("2a", "2b", "2c", "2d")));
        flightRepository.save(highCapacity);

        Flight otherAirlineCheap = new Flight("300", "AI", "DEL", "BLR", 2, 20, 22);
        otherAirlineCheap.addFareType(new FareType("F1", new BigDecimal("1500"), List.of("3a", "3b", "3c")));
        flightRepository.save(otherAirlineCheap);

        searchService = new FlightSearchServiceImpl(flightRepository, new SortStrategyFactory());
    }

    @Test
    void searchOnlyReturnsFareTypesWithEnoughSeats() {
        List<FlightSearchResult> results = searchService.search("DEL", "BLR", 2, 3);

        assertEquals(2, results.size());
        assertTrue(results.stream().noneMatch(r -> r.flightNumber().equals("100")));
    }

    @Test
    void searchByPreferredAirlineFiltersAndSortsDescendingByPrice() {
        List<FlightSearchResult> results = searchService.searchByPreferredAirline(
                "DEL", "BLR", 2, 1, "AI", SortField.PRICE, SortOrder.DESC);

        assertEquals(2, results.size());
        assertEquals("200", results.get(0).flightNumber());
        assertEquals("300", results.get(1).flightNumber());
    }
}
