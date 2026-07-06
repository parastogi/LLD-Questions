package org.lld.services.discount;

import org.lld.entities.enums.DiscountCode;

/**
 * FLAT100: subtract a flat amount, but only when the subtotal meets the threshold.
 * If FLAT100 was "applied" on a bill whose subtotal is below the threshold, it simply has no
 * effect on recompute — which is exactly why storing codes and recomputing (rather than
 * mutating a running total at apply time) keeps this correct with no special-casing.
 */
public class FlatDiscountStrategy implements DiscountStrategy {

    private static final long MIN_SUBTOTAL = 500;

    @Override
    public void apply(DiscountContext ctx) {
        if (!ctx.isApplied(DiscountCode.FLAT100)) {
            return;
        }
        if (ctx.getSubtotal() < MIN_SUBTOTAL) {
            return; // threshold not met -> no effect
        }
        long amount = DiscountCode.FLAT100.getValue(); // 100
        ctx.setPayable(Math.max(0, ctx.getPayable() - amount));
    }
}
