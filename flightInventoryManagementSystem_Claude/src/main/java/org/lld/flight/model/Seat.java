package org.lld.flight.model;

public class Seat {

    private final String seatNumber;
    private SeatStatus status;

    public Seat(String seatNumber) {
        this.seatNumber = seatNumber;
        this.status = SeatStatus.AVAILABLE;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public boolean isAvailable() {
        return status == SeatStatus.AVAILABLE;
    }

    public void markBooked() {
        this.status = SeatStatus.BOOKED;
    }
}
