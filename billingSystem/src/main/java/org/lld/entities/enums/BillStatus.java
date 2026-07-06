package org.lld.entities.enums;

/**
 * A bill's lifecycle. It is created OPEN, can accept discounts while OPEN, and moves to PAID
 * exactly once. Modelling this as an explicit state (rather than a loose boolean) makes the
 * "a bill can be paid at most once" and "discounts only while open" rules easy to enforce.
 */
public enum BillStatus {
    OPEN,
    PAID
}
