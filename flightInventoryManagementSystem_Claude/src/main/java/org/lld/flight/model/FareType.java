package org.lld.flight.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A priced inventory bucket within a flight (e.g. F1, F2). Owns its own seat
 * map so availability for one fare type never affects another fare type on
 * the same flight.
 */
public class FareType {

    private final String fareId;
    private final BigDecimal price;
    private final Map<String, Seat> seats = new LinkedHashMap<>();

    public FareType(String fareId, BigDecimal price, List<String> seatNumbers) {
        this.fareId = fareId;
        this.price = price;
        for (String seatNumber : seatNumbers) {
            seats.put(seatNumber, new Seat(seatNumber));
        }
    }

    public String getFareId() {
        return fareId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public List<String> getAvailableSeatNumbers() {
        return seats.values().stream()
                .filter(Seat::isAvailable)
                .map(Seat::getSeatNumber)
                .toList();
    }

    public int getAvailableSeatCount() {
        return (int) seats.values().stream().filter(Seat::isAvailable).count();
    }

    public boolean hasSeat(String seatNumber) {
        return seats.containsKey(seatNumber);
    }

    public boolean isSeatAvailable(String seatNumber) {
        Seat seat = seats.get(seatNumber);
        return seat != null && seat.isAvailable();
    }

    /**
     * Marks all given seats as booked. Caller is responsible for validating
     * availability beforehand; this method assumes it will not fail.
     */
    public void markSeatsBooked(List<String> seatNumbers) {
        for (String seatNumber : seatNumbers) {
            seats.get(seatNumber).markBooked();
        }
    }
}
