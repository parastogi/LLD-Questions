package org.lld.flight.command;

/**
 * One driver instruction (AddUser / SearchFlight / Book / ...). Each command
 * knows how to parse its own arguments and print its own output format, so
 * new commands never require touching existing ones - only a new
 * registration in CommandFactory.
 */
public interface Command {
    void execute();
}
