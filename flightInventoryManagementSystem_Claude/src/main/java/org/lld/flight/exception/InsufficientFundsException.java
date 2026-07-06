package org.lld.flight.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends FlightInventoryException {
    public InsufficientFundsException(String userId, BigDecimal required, BigDecimal available) {
        super("User " + userId + " has insufficient funds: required " + required + ", available " + available);
    }
}
