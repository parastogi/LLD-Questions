package org.lld.flight.service;

import org.lld.flight.dto.BookingReceipt;
import org.lld.flight.dto.BookingRequest;
import org.lld.flight.exception.FareTypeNotFoundException;
import org.lld.flight.exception.FlightNotFoundException;
import org.lld.flight.model.FareType;
import org.lld.flight.model.Flight;
import org.lld.flight.model.User;
import org.lld.flight.repository.FlightRepository;
import org.lld.flight.service.validation.BookingContext;
import org.lld.flight.service.validation.BookingValidator;

import java.math.BigDecimal;
import java.util.List;

public class BookingServiceImpl implements BookingService {

    private final FlightRepository flightRepository;
    private final UserService userService;
    private final List<BookingValidator> validators;

    public BookingServiceImpl(FlightRepository flightRepository, UserService userService,
                               List<BookingValidator> validators) {
        this.flightRepository = flightRepository;
        this.userService = userService;
        this.validators = validators;
    }

    @Override
    public BookingReceipt book(BookingRequest request) {
        User user = userService.getUser(request.userId());
        Flight flight = flightRepository.findByKey(request.flightNumber(), request.airline(), request.departDate())
                .filter(f -> f.getFrom().equalsIgnoreCase(request.from()) && f.getTo().equalsIgnoreCase(request.to()))
                .orElseThrow(() -> new FlightNotFoundException(request.flightNumber(), request.airline(), request.departDate()));
        FareType fareType = flight.getFareType(request.fareId())
                .orElseThrow(() -> new FareTypeNotFoundException(request.fareId(), request.flightNumber()));

        BookingContext context = new BookingContext(user, flight, fareType, request.seatNumbers());
        for (BookingValidator validator : validators) {
            validator.validate(context);
        }

        BigDecimal totalCost = fareType.getPrice().multiply(BigDecimal.valueOf(request.seatNumbers().size()));
        fareType.markSeatsBooked(request.seatNumbers());
        user.deduct(totalCost);

        return new BookingReceipt(
                user.getUserId(),
                flight.getFlightNumber(),
                flight.getAirline(),
                fareType.getFareId(),
                request.seatNumbers(),
                totalCost,
                user.getFunds()
        );
    }
}
