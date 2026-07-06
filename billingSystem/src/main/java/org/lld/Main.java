package org.lld;

import org.lld.services.BillingService;
import org.lld.services.BillingSystem;

import java.util.List;

/**
 * A tiny self-checking harness. In a machine-coding round this doubles as your safety net:
 * it replays every worked example from the problem statement and asserts the EXACT outputs,
 * plus a few contract edge cases. If this prints "ALL CHECKS PASSED", the contract holds.
 */
public class Main {

    private static int passed = 0;

    public static void main(String[] args) {
        BillingService system = new BillingSystem();

        // ---- Example 1: basic bill + percentage discount + payment earns points ----
        check("B1", system.createBill("C1", List.of("book|200|1", "pen|10|5")));
        check(225L, system.applyDiscount("B1", "P10"));
        check(225L, system.applyDiscount("B1", "FLAT100")); // subtotal 250 < 500 -> no effect
        check("PAID|final=225|pointsEarned=2|totalPoints=2|level=BRONZE",
                system.payBill("B1", 225));

        // ---- Example 2: multiple discounts incl. REDEEM (points used + earned) ----
        check("B2", system.createBill("C1", List.of("shoes|600|1", "tshirt|200|2")));
        check(800L, system.applyDiscount("B2", "P20"));
        check(700L, system.applyDiscount("B2", "FLAT100"));
        check(698L, system.applyDiscount("B2", "REDEEM")); // uses C1's 2 points from B1
        check("PAID|final=698|pointsEarned=6|totalPoints=6|level=BRONZE",
                system.payBill("B2", 698));

        // ---- Example 3: invalid payment amount does not change state or points ----
        check("B3", system.createBill("C2", List.of("mouse|499|1")));
        check(450L, system.applyDiscount("B3", "P10"));
        check("ERROR", system.payBill("B3", 449)); // must match exactly -> ERROR, bill stays open

        // ---- Extra contract edge cases worth demonstrating ----
        check(450L, system.applyDiscount("B3", "NOPE"));   // unknown code -> no-op, returns payable
        check(-1L, system.applyDiscount("B1", "P10"));     // already-paid bill -> -1
        check(-1L, system.applyDiscount("BXX", "P10"));    // unknown bill -> -1
        check("ERROR", system.createBill("", List.of("a|1|1")));       // empty customerId
        check("ERROR", system.createBill("C9", List.of("bad|x|1")));   // malformed price
        check(450L, system.applyDiscount("B3", "P10"));    // idempotent: re-apply, same payable
        check("PAID|final=450|pointsEarned=4|totalPoints=4|level=BRONZE",
                system.payBill("B3", 450));                // now B3 pays correctly

        System.out.println("\nALL CHECKS PASSED (" + passed + " assertions).");
    }

    private static void check(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError("FAILED: expected <" + expected + "> but got <" + actual + ">");
        }
        passed++;
        System.out.println("OK   " + actual);
    }
}
