package org.lld.services;

import java.util.List;

/**
 * The public contract of the system — exactly the three methods the grader/interviewer calls.
 * Signatures mirror the problem statement verbatim (String ids, long money, String receipt),
 * because matching the contract exactly is the single most important thing in a machine-coding
 * round. Coding to this interface (not the concrete class) keeps callers decoupled (DIP).
 */
public interface BillingService {

    /** Returns the new bill id ("B1", "B2", ...) or "ERROR" for invalid input. */
    String createBill(String customerId, List<String> cartItems);

    /** Returns the current payable after applying the code, or -1 if the bill is invalid/paid. */
    long applyDiscount(String billId, String discountCode);

    /** Returns the receipt string on success, or "ERROR" on invalid state / amount mismatch. */
    String payBill(String billId, long amountPaid);
}
