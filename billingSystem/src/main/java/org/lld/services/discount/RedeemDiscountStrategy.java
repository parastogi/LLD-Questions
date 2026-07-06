package org.lld.services.discount;

import org.lld.entities.enums.DiscountCode;

/**
 * REDEEM: spend the customer's loyalty points as cash (1 point = 1 dollar), but capped at 20%
 * of the payable *after* the percentage and flat discounts have been applied. This is why the
 * redeem strategy MUST run last in the pipeline — its cap depends on the running payable.
 *
 * Crucially, this only *records* how many points would be redeemed (on the context). The
 * points are not deducted from the customer here; that happens in payBill and only if payment
 * actually succeeds, so an unpaid bill never costs the customer points.
 */
public class RedeemDiscountStrategy implements DiscountStrategy {

    private static final long CAP_PERCENT = 20;

    @Override
    public void apply(DiscountContext ctx) {
        if (!ctx.isApplied(DiscountCode.REDEEM)) {
            return;
        }
        long cap = ctx.getPayable() * CAP_PERCENT / 100; // floor(currentPayable * 20 / 100)
        long redeemable = Math.min(ctx.getCustomer().getPoints(), cap);
        ctx.setPointsRedeemed(redeemable);
        ctx.setPayable(Math.max(0, ctx.getPayable() - redeemable));
    }
}
