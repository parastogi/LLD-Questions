package org.lld.entities.enums;

import java.util.Optional;

/**
 * The supported discount codes. Each code carries its {@link DiscountType} and a numeric
 * value whose meaning depends on the type:
 *   - PERCENTAGE -> the percent to take off subtotal (P10 = 10, P20 = 20)
 *   - FLAT       -> the flat amount to subtract (FLAT100 = 100)
 *   - REDEEM     -> unused (redemption is computed from customer points at runtime)
 *
 * Making the code data-driven means adding, say, P30 is a one-line enum change and the
 * percentage strategy picks it up automatically (Open/Closed Principle).
 */
public enum DiscountCode {
    P10(DiscountType.PERCENTAGE, 10),
    P20(DiscountType.PERCENTAGE, 20),
    FLAT100(DiscountType.FLAT, 100),
    REDEEM(DiscountType.REDEEM, 0);

    private final DiscountType type;
    private final int value;

    DiscountCode(DiscountType type, int value) {
        this.type = type;
        this.value = value;
    }

    public DiscountType getType() {
        return type;
    }

    public int getValue() {
        return value;
    }

    /** Safe lookup: returns empty for unknown codes so callers can honour the "ignore" contract. */
    public static Optional<DiscountCode> fromString(String code) {
        if (code == null) {
            return Optional.empty();
        }
        for (DiscountCode c : values()) {
            if (c.name().equals(code)) {
                return Optional.of(c);
            }
        }
        return Optional.empty();
    }
}
