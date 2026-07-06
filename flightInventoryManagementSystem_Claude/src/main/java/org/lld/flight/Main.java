package org.lld.flight;

import org.lld.flight.command.CommandFactory;
import org.lld.flight.loader.FlightDataSeeder;
import org.lld.flight.repository.FlightRepository;
import org.lld.flight.repository.InMemoryFlightRepository;
import org.lld.flight.repository.InMemoryUserRepository;
import org.lld.flight.repository.UserRepository;
import org.lld.flight.service.BookingService;
import org.lld.flight.service.BookingServiceImpl;
import org.lld.flight.service.FlightSearchService;
import org.lld.flight.service.FlightSearchServiceImpl;
import org.lld.flight.service.UserService;
import org.lld.flight.service.UserServiceImpl;
import org.lld.flight.service.sort.SortStrategyFactory;
import org.lld.flight.service.validation.BookingValidator;
import org.lld.flight.service.validation.SeatAvailabilityValidator;
import org.lld.flight.service.validation.SufficientFundsValidator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Composition root: wires repositories, services, and the command dispatcher,
 * then drives them off a file of commands (default: resources/commands.txt,
 * or a path passed as the first CLI argument).
 */
public class Main {

    public static void main(String[] args) throws IOException {
        FlightRepository flightRepository = new InMemoryFlightRepository();
        UserRepository userRepository = new InMemoryUserRepository();
        new FlightDataSeeder(flightRepository).seed();

        UserService userService = new UserServiceImpl(userRepository);
        FlightSearchService flightSearchService = new FlightSearchServiceImpl(flightRepository, new SortStrategyFactory());
        List<BookingValidator> validators = List.of(new SeatAvailabilityValidator(), new SufficientFundsValidator());
        BookingService bookingService = new BookingServiceImpl(flightRepository, userService, validators);

        CommandFactory commandFactory = new CommandFactory(userService, flightSearchService, bookingService);

        for (String line : readCommands(args)) {
            String trimmed = line.strip();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            try {
                commandFactory.create(trimmed).execute();
            } catch (Exception e) {
                System.out.println("Error processing command [" + trimmed + "]: " + e.getMessage());
            }
        }
    }

    private static List<String> readCommands(String[] args) throws IOException {
        if (args.length > 0) {
            return Files.readAllLines(Path.of(args[0]));
        }
        try (InputStream in = Main.class.getResourceAsStream("/commands.txt")) {
            if (in == null) {
                throw new IOException("commands.txt not found on classpath; pass a file path as the first argument instead.");
            }
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                return reader.lines().toList();
            }
        }
    }
}
