package org.lld.flight.command;

import org.lld.flight.dto.BookingReceipt;
import org.lld.flight.dto.BookingRequest;
import org.lld.flight.exception.FlightInventoryException;
import org.lld.flight.service.BookingService;

import java.util.Arrays;
import java.util.List;

/**
 * Book userId, from, to, flightNumber, airline, departDate, fareId, seat1, seat2, ...
 */
public class BookFlightCommand implements Command {

    private final BookingRequest request;
    private final BookingService bookingService;

    public BookFlightCommand(String[] args, BookingService bookingService) {
        List<String> seatNumbers = Arrays.asList(args).subList(7, args.length);
        this.request = new BookingRequest(
                args[0], args[1], args[2], args[3], args[4], Integer.parseInt(args[5]), args[6], seatNumbers);
        this.bookingService = bookingService;
    }

    @Override
    public void execute() {
        try {
            BookingReceipt receipt = bookingService.book(request);
            System.out.printf("Booking confirmed: user=%s, flight=%s/%s, fare=%s, seats=%s, charged=%s, remainingFunds=%s%n",
                    receipt.userId(), receipt.flightNumber(), receipt.airline(), receipt.fareId(),
                    receipt.seatNumbers(), receipt.amountCharged(), receipt.remainingFunds());
        } catch (FlightInventoryException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
}
