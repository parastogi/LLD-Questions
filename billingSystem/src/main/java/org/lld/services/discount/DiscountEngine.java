package org.lld.services.discount;

import org.lld.entities.Bill;
import org.lld.entities.Customer;

import java.util.List;

/**
 * Orchestrates the discount pipeline in the strict order the spec mandates:
 *
 *     subtotal  ->  percentage  ->  flat  ->  redeem  ->  clamp at 0
 *
 * The engine is pure and deterministic: it recomputes from the subtotal on every call and
 * holds no per-bill state. That is what makes applyDiscount() and payBill() always agree on
 * the payable amount — there is a single source of truth for pricing.
 *
 * The pipeline is an ordered list of strategies, so the ordering rule is expressed as data,
 * not buried in control flow. Adding a new phase = add a strategy in the right position.
 */
public class DiscountEngine {

    private final List<DiscountStrategy> pipeline;

    public DiscountEngine() {
        // Order matters and encodes the spec's computation order.
        this.pipeline = List.of(
                new PercentageDiscountStrategy(),
                new FlatDiscountStrategy(),
                new RedeemDiscountStrategy()
        );
    }

    /** Returns the fully-computed context (payable + points that would be redeemed). */
    public DiscountContext compute(Bill bill, Customer customer) {
        DiscountContext ctx = new DiscountContext(bill.getSubtotal(), customer, bill.getAppliedCodes());
        for (DiscountStrategy strategy : pipeline) {
            strategy.apply(ctx);
        }
        ctx.setPayable(Math.max(0, ctx.getPayable())); // payable must never go below 0
        return ctx;
    }
}
