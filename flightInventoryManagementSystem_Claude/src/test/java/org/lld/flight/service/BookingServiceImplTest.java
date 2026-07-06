package org.lld.flight.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.lld.flight.dto.BookingReceipt;
import org.lld.flight.dto.BookingRequest;
import org.lld.flight.exception.FlightNotFoundException;
import org.lld.flight.exception.InsufficientFundsException;
import org.lld.flight.exception.SeatUnavailableException;
import org.lld.flight.exception.UserNotFoundException;
import org.lld.flight.model.FareType;
import org.lld.flight.model.Flight;
import org.lld.flight.repository.FlightRepository;
import org.lld.flight.repository.InMemoryFlightRepository;
import org.lld.flight.repository.InMemoryUserRepository;
import org.lld.flight.repository.UserRepository;
import org.lld.flight.service.validation.BookingValidator;
import org.lld.flight.service.validation.SeatAvailabilityValidator;
import org.lld.flight.service.validation.SufficientFundsValidator;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingServiceImplTest {

    private BookingService bookingService;
    private UserService userService;

    @BeforeEach
    void setUp() {
        FlightRepository flightRepository = new InMemoryFlightRepository();
        Flight flight = new Flight("1", "6E", "DEL", "BOM", 1, 10, 13);
        flight.addFareType(new FareType("F1", new BigDecimal("1000"), List.of("a", "b", "c")));
        flightRepository.save(flight);

        UserRepository userRepository = new InMemoryUserRepository();
        userService = new UserServiceImpl(userRepository);
        userService.addUser("u1", "Vinit", new BigDecimal("2500"));

        List<BookingValidator> validators = List.of(new SeatAvailabilityValidator(), new SufficientFundsValidator());
        bookingService = new BookingServiceImpl(flightRepository, userService, validators);
    }

    private BookingRequest request(String userId, List<String> seats) {
        return new BookingRequest(userId, "DEL", "BOM", "1", "6E", 1, "F1", seats);
    }

    @Test
    void booksSeatsAndDeductsFunds() {
        BookingReceipt receipt = bookingService.book(request("u1", List.of("a", "b")));

        assertEquals(new BigDecimal("2000"), receipt.amountCharged());
        assertEquals(new BigDecimal("500"), receipt.remainingFunds());
        assertEquals(new BigDecimal("500"), userService.getUser("u1").getFunds());
    }

    @Test
    void rejectsBookingWhenFundsAreInsufficient() {
        assertThrows(InsufficientFundsException.class, () -> bookingService.book(request("u1", List.of("a", "b", "c"))));
        // no funds should have been deducted on a failed booking
        assertEquals(new BigDecimal("2500"), userService.getUser("u1").getFunds());
    }

    @Test
    void rejectsBookingWhenSeatAlreadyTaken() {
        bookingService.book(request("u1", List.of("a")));

        userService.addUser("u2", "Neha", new BigDecimal("2500"));
        assertThrows(SeatUnavailableException.class, () -> bookingService.book(request("u2", List.of("a"))));
    }

    @Test
    void rejectsBookingForUnknownUser() {
        assertThrows(UserNotFoundException.class, () -> bookingService.book(request("ghost", List.of("a"))));
    }

    @Test
    void rejectsBookingForUnknownFlight() {
        BookingRequest badFlight = new BookingRequest("u1", "DEL", "BOM", "999", "6E", 1, "F1", List.of("a"));
        assertThrows(FlightNotFoundException.class, () -> bookingService.book(badFlight));
    }
}
