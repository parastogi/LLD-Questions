package org.lld.flight.loader;

import org.lld.flight.model.FareType;
import org.lld.flight.model.Flight;
import org.lld.flight.repository.FlightRepository;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Simulates the supplier feed by seeding sample inventory into the
 * repository. In a real system this would be replaced by an adapter that
 * pulls from the supplier's API/file feed instead - FlightRepository is the
 * only interface the rest of the app depends on either way, so swapping the
 * source is a new adapter class, not a rewrite.
 */
public class FlightDataSeeder {

    private final FlightRepository flightRepository;

    public FlightDataSeeder(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    public void seed() {
        seedSampleTable();
        seedDelBomFlights();
    }

    private void addFare(String flightNumber, String airline, String from, String to,
                          int departDate, double departTime, double arrivalTime,
                          String fareId, String price, String... seats) {
        Flight flight = flightRepository.findByKey(flightNumber, airline, departDate)
                .orElseGet(() -> {
                    Flight created = new Flight(flightNumber, airline, from, to, departDate, departTime, arrivalTime);
                    flightRepository.save(created);
                    return created;
                });
        flight.addFareType(new FareType(fareId, new BigDecimal(price), Arrays.asList(seats)));
    }

    private void seedSampleTable() {
        addFare("123", "6E", "DEL", "BLR", 2, 10, 11, "F1", "2000", "1b", "2c", "4e");
        addFare("156", "6E", "DEL", "BLR", 2, 14, 15, "F2", "4000", "4e");
        addFare("234", "6E", "DEL", "HYD", 2, 15, 16, "F3", "1000",
                "7c", "7d", "12c", "5f", "8e", "7e", "4d", "3e", "4a", "10a");
        addFare("456", "6E", "AMD", "CCU", 2, 18, 22, "F5", "10000",
                "7c", "7d", "12c", "5f", "8e", "7e", "4d", "3e", "4a", "10a");
        addFare("987", "SJ", "DEL", "BLR", 2, 11, 16, "F11", "2500", "12c", "5f", "8e", "3e", "4a", "10a");
        addFare("1001", "SJ", "DEL", "HYD", 2, 9, 12, "F1", "2300", "8e", "7e", "4d", "6a", "15a");
        addFare("890", "SJ", "DEL", "AMD", 2, 12, 18, "F2", "2100", "45e", "30a", "1e", "4e", "7c", "7d", "12c");
        addFare("999", "SJ", "DEL", "HYD", 2, 8, 12, "F1d", "2900",
                "1e", "4e", "7d", "12c", "5f", "8e", "7e", "4d", "3e", "4a", "10a");
        addFare("432", "UK", "DEL", "BLR", 2, 18, 20, "F1x", "2000",
                "5a", "10b", "34e", "20c", "20a", "8b", "8a", "9b");
        addFare("444", "UK", "BLR", "DEL", 2, 11, 13, "F1d", "4300", "12a", "13b");
        addFare("456", "UK", "DEL", "BLR", 2, 19, 21, "F1", "2800", "5a", "10b", "34e", "20c", "3e", "4a", "10a");
        addFare("654", "AI", "DEL", "BLR", 2, 21, 23, "F1", "3600", "41a", "44b", "44c", "12d");
        addFare("236", "AI", "DEL", "BLR", 2, 17, 19, "F1", "6700",
                "20c", "20a", "8b", "9b", "10c", "21a", "18b", "18a", "19b");
        addFare("980", "QP", "DEL", "BLR", 2, 13, 14, "F1", "1500", "1a", "1b", "1c", "1d");
        addFare("875", "QP", "DEL", "BLR", 2, 10, 12, "F1", "2800", "4a", "1b", "11c", "21d");
        addFare("989", "QP", "DEL", "BLR", 2, 19, 21, "F1", "3400", "34a", "41c", "11c", "7d");
        addFare("998", "QP", "DEL", "BLR", 2, 18, 22, "F1", "4500", "34a", "41c", "11c", "7d");
        addFare("123", "6E", "DEL", "BLR", 2, 10, 11, "F11", "2100", "3b", "12c");
        addFare("156", "6E", "DEL", "BLR", 2, 14, 15, "F21", "4300", "41e");
        addFare("234", "6E", "DEL", "HYD", 2, 15, 16, "Fx3", "2000", "28a", "12e", "14e", "10f");
        addFare("456", "6E", "AMD", "CCU", 2, 18, 22, "F5x", "4000", "17c", "17d", "15c", "51f", "81e");
    }

    private void seedDelBomFlights() {
        // Additional supplier inventory backing the Book test scenarios, which
        // reference a DEL -> BOM route/flight numbers not in the printed sample table.
        addFare("111", "6E", "DEL", "BOM", 2, 10, 13, "F1", "1000", "10a", "11c", "20b", "15d");
        addFare("211", "6E", "DEL", "BOM", 2, 16, 19, "F2", "800", "10a", "11c", "20b", "5f");
        addFare("141", "6E", "DEL", "BOM", 2, 14, 17, "F4", "1200", "32e", "33a");
    }
}
