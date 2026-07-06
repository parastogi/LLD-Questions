package org.lld.services.discount;

import org.lld.entities.Customer;
import org.lld.entities.enums.DiscountCode;

import java.util.Set;

/**
 * Mutable scratch space for ONE pricing computation.
 *
 * The inputs (subtotal, customer, appliedCodes) are fixed for the duration of a compute;
 * each strategy in the pipeline reads them and progressively updates {@code payable} and
 * {@code pointsRedeemed}. A brand-new context is created on every recompute, so there is no
 * way for stale discount state to leak between calls.
 *
 * Splitting this "working state" from the entities keeps Bill/Customer free of transient
 * calculation fields.
 */
public class DiscountContext {

    // --- inputs (read-only for the duration of the computation) ---
    private final long subtotal;
    private final Customer customer;
    private final Set<DiscountCode> appliedCodes;

    // --- outputs (progressively filled in by the strategy pipeline) ---
    private long payable;
    private long pointsRedeemed;

    public DiscountContext(long subtotal, Customer customer, Set<DiscountCode> appliedCodes) {
        this.subtotal = subtotal;
        this.customer = customer;
        this.appliedCodes = appliedCodes;
        this.payable = subtotal;   // the pipeline always starts from the raw subtotal
        this.pointsRedeemed = 0;
    }

    public long getSubtotal() {
        return subtotal;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Set<DiscountCode> getAppliedCodes() {
        return appliedCodes;
    }

    public boolean isApplied(DiscountCode code) {
        return appliedCodes.contains(code);
    }

    public long getPayable() {
        return payable;
    }

    public void setPayable(long payable) {
        this.payable = payable;
    }

    public long getPointsRedeemed() {
        return pointsRedeemed;
    }

    public void setPointsRedeemed(long pointsRedeemed) {
        this.pointsRedeemed = pointsRedeemed;
    }
}
