package org.lld.entities.enums;

/**
 * Loyalty tier derived purely from a customer's current point balance. Keeping the ranges
 * on the enum (and the {@link #fromPoints} lookup here) means the level rule lives in exactly
 * one place instead of being scattered across if/else blocks in the payment flow.
 */
public enum CustomerLevel {
    BRONZE(0, 99),
    SILVER(100, 499),
    GOLD(500, 1999),
    PLATINUM(2000, Long.MAX_VALUE);

    private final long minPoints;
    private final long maxPoints;

    CustomerLevel(long minPoints, long maxPoints) {
        this.minPoints = minPoints;
        this.maxPoints = maxPoints;
    }

    public static CustomerLevel fromPoints(long points) {
        for (CustomerLevel level : values()) {
            if (points >= level.minPoints && points <= level.maxPoints) {
                return level;
            }
        }
        // Points are non-negative by construction, so BRONZE is a safe fall-through.
        return BRONZE;
    }
}
