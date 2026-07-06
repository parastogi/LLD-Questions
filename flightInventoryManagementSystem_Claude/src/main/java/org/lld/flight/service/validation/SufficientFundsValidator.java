package org.lld.flight.service.validation;

import org.lld.flight.exception.InsufficientFundsException;
import org.lld.flight.model.User;

import java.math.BigDecimal;

public class SufficientFundsValidator implements BookingValidator {

    @Override
    public void validate(BookingContext context) {
        User user = context.user();
        BigDecimal totalCost = context.fareType().getPrice()
                .multiply(BigDecimal.valueOf(context.seatNumbers().size()));
        if (!user.canAfford(totalCost)) {
            throw new InsufficientFundsException(user.getUserId(), totalCost, user.getFunds());
        }
    }
}
