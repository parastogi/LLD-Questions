package org.lld.entities;

import org.lld.entities.enums.CustomerLevel;

/**
 * A customer and their loyalty balance. This is a "rich" entity, not a bag of getters/setters:
 * the point arithmetic and level derivation live here because they are invariants of the
 * customer, not of the billing service (avoids an anemic domain model).
 */
public class Customer {

    private final String id;
    private long points;

    public Customer(String id) {
        this.id = id;
        this.points = 0;
    }

    public String getId() {
        return id;
    }

    public long getPoints() {
        return points;
    }

    /** Level is always derived from the live balance, never stored, so it can never drift. */
    public CustomerLevel getLevel() {
        return CustomerLevel.fromPoints(points);
    }

    /**
     * Applies the outcome of a successful payment: first deduct redeemed points, then add the
     * newly earned points (order per spec). Net effect on the balance is the same either way,
     * but expressing it in one atomic call keeps the sequence honest and testable.
     */
    public void settlePoints(long redeemed, long earned) {
        this.points = this.points - redeemed + earned;
    }
}
