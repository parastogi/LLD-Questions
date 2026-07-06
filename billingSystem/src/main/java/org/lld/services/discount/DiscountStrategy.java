package org.lld.services.discount;

/**
 * Strategy pattern: one implementation per discount *phase* (percentage, flat, redeem).
 *
 * Each strategy is self-guarding — it inspects the context to decide whether it applies — and
 * updates the payable / redeemed points in place. The engine simply runs them in a fixed order.
 *
 * Why phases and not one-strategy-per-code? Because the spec's rules ("highest percentage
 * wins", "flat only if subtotal >= 500", a strict computation order) are about how discount
 * *types compose*, not about individual codes. Grouping by phase models that directly.
 */
public interface DiscountStrategy {

    void apply(DiscountContext context);
}
