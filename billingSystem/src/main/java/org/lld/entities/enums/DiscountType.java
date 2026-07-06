package org.lld.entities.enums;

/**
 * The family a discount code belongs to. Driving behaviour off the *type* (instead of the
 * specific code) is what lets us add new codes later without touching the strategies.
 */
public enum DiscountType {
    PERCENTAGE,
    FLAT,
    REDEEM
}
