package org.lld.flight.command;

import org.lld.flight.service.BookingService;
import org.lld.flight.service.FlightSearchService;
import org.lld.flight.service.UserService;

import java.util.Arrays;

/**
 * Parses one raw driver line into a Command. Tokens may be separated by
 * commas, whitespace, or both, so both "AddUser u1 Vinit 5000" and
 * "Book u1, DEL, BOM, ..." style input work.
 *
 * SearchFlight is overloaded on arity: 4 args is a plain search, 7 args is
 * the preferred-airline/sort bonus search - matching the two shapes the
 * spec's test cases actually send under the same command keyword.
 */
public class CommandFactory {

    private final UserService userService;
    private final FlightSearchService flightSearchService;
    private final BookingService bookingService;

    public CommandFactory(UserService userService, FlightSearchService flightSearchService,
                           BookingService bookingService) {
        this.userService = userService;
        this.flightSearchService = flightSearchService;
        this.bookingService = bookingService;
    }

    public Command create(String rawLine) {
        String[] tokens = rawLine.trim().split("[,\\s]+");
        String keyword = tokens[0].toUpperCase();
        String[] args = Arrays.copyOfRange(tokens, 1, tokens.length);

        return switch (keyword) {
            case "ADDUSER" -> new AddUserCommand(args, userService);
            case "BOOK" -> new BookFlightCommand(args, bookingService);
            case "SEARCHFLIGHT" -> switch (args.length) {
                case 4 -> new SearchFlightCommand(args, flightSearchService);
                case 7 -> new SearchFlightByPreferredAirlineCommand(args, flightSearchService);
                default -> throw new IllegalArgumentException(
                        "SearchFlight expects 4 args (basic) or 7 args (preferred airline), got " + args.length);
            };
            case "SEARCHFLIGHTBYPREFERREDAIRLINE" -> new SearchFlightByPreferredAirlineCommand(args, flightSearchService);
            default -> throw new IllegalArgumentException("Unknown command: " + tokens[0]);
        };
    }
}
