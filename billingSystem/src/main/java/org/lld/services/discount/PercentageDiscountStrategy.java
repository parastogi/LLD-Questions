package org.lld.services.discount;

import org.lld.entities.enums.DiscountCode;
import org.lld.entities.enums.DiscountType;

/**
 * "At most one percentage code is effective; if several are applied, the highest wins."
 *
 * We scan every applied PERCENTAGE code and keep the max percent, then take it off the
 * *subtotal* (per spec: percentDiscount = subtotal * percent / 100, integer floor).
 * Because we read the percent value straight off the enum, adding a new percentage code
 * later requires zero changes to this class.
 */
public class PercentageDiscountStrategy implements DiscountStrategy {

    @Override
    public void apply(DiscountContext ctx) {
        int bestPercent = 0;
        for (DiscountCode code : ctx.getAppliedCodes()) {
            if (code.getType() == DiscountType.PERCENTAGE) {
                bestPercent = Math.max(bestPercent, code.getValue());
            }
        }
        if (bestPercent == 0) {
            return; // no percentage code applied
        }
        long discount = ctx.getSubtotal() * bestPercent / 100; // integer division == floor
        ctx.setPayable(ctx.getPayable() - discount);
    }
}
