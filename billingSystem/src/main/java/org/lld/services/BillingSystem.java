package org.lld.services;

import org.lld.entities.Bill;
import org.lld.entities.Customer;
import org.lld.entities.Item;
import org.lld.entities.enums.DiscountCode;
import org.lld.services.discount.DiscountContext;
import org.lld.services.discount.DiscountEngine;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;

/**
 * Facade over the whole system. It owns the in-memory stores (customers, bills), the id
 * sequence, and the {@link DiscountEngine}, and exposes the three coarse-grained operations.
 *
 * Its job is orchestration + validation + state transitions ONLY. It contains no discount
 * arithmetic (that lives in the strategies) and no point/level rules (those live on the
 * entities/enums). This is what keeps each method short and each rule in exactly one place.
 */
public class BillingSystem implements BillingService {

    private static final String ERROR = "ERROR";
    private static final long INVALID = -1L;

    private final Map<String, Customer> customers = new HashMap<>();
    private final Map<String, Bill> bills = new HashMap<>();
    private final DiscountEngine discountEngine;

    private long billSequence = 0; // drives the deterministic B1, B2, B3, ... ids

    public BillingSystem() {
        this.discountEngine = new DiscountEngine();
    }

    /** Constructor injection so the engine can be swapped/mocked in tests (Dependency Inversion). */
    public BillingSystem(DiscountEngine discountEngine) {
        this.discountEngine = discountEngine;
    }

    @Override
    public String createBill(String customerId, List<String> cartItems) {
        if (customerId == null || customerId.isEmpty()) {
            return ERROR;
        }
        if (cartItems == null || cartItems.isEmpty()) {
            return ERROR;
        }

        long subtotal;
        try {
            subtotal = computeSubtotal(cartItems);
        } catch (IllegalArgumentException badLine) {
            return ERROR; // any malformed line invalidates the whole bill
        }

        // Customers persist across bills (Example 2 reuses C1's points), so get-or-create.
        Customer customer = customers.computeIfAbsent(customerId, Customer::new);

        String billId = "B" + (++billSequence);
        bills.put(billId, new Bill(billId, customer.getId(), subtotal));
        return billId;
    }

    @Override
    public long applyDiscount(String billId, String discountCode) {
        Bill bill = bills.get(billId);
        if (bill == null || !bill.isOpen()) {
            return INVALID;
        }
        Customer customer = customers.get(bill.getCustomerId());

        // Unknown code -> ignore it, but still return the (unchanged) current payable.
        Optional<DiscountCode> code = DiscountCode.fromString(discountCode);
        code.ifPresent(bill::applyCode); // Set dedupes -> idempotent for free

        long payable = discountEngine.compute(bill, customer).getPayable();
        bill.setPaybleAmount(payable);
        return payable;
    }

    @Override
    public String payBill(String billId, long amountPaid) {
        Bill bill = bills.get(billId);
        if (bill == null || !bill.isOpen()) {
            return ERROR;
        }
        Customer customer = customers.get(bill.getCustomerId());

        DiscountContext pricing = discountEngine.compute(bill, customer);
        long payable = pricing.getPayable();
        if (amountPaid != payable) {
            return ERROR; // must match exactly; no state change
        }

        // Commit: redeem points (if any), earn new points, flip to PAID.
        long earned = payable / 100; // floor
        customer.settlePoints(pricing.getPointsRedeemed(), earned);
        bill.markPaid();

        return String.format(
                "PAID|final=%d|pointsEarned=%d|totalPoints=%d|level=%s",
                payable, earned, customer.getPoints(), customer.getLevel());
    }

    private long computeSubtotal(List<String> cartItems) {
        long subtotal = 0;
        for (String raw : cartItems) {
            subtotal += Item.parse(raw).subtotal();
        }
        return subtotal;
    }
}
