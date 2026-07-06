package org.lld.flight.service.validation;

/**
 * One booking business rule. BookingService runs an injected list of these,
 * so a new rule (e.g. max seats per booking) is a new implementation added
 * to that list - BookingService itself never changes.
 */
public interface BookingValidator {
    void validate(BookingContext context);
}
