package org.lld.flight.dto;

import java.math.BigDecimal;
import java.util.List;

public record BookingReceipt(
        String userId,
        String flightNumber,
        String airline,
        String fareId,
        List<String> seatNumbers,
        BigDecimal amountCharged,
        BigDecimal remainingFunds
) {
}
