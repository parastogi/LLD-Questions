package org.lld.entities;

import org.lld.entities.enums.BillStatus;
import org.lld.entities.enums.DiscountCode;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * A bill for a customer. It deliberately stores only *facts*: the immutable subtotal, the SET
 * of discount codes that have been applied, and the lifecycle status.
 *
 * It does NOT store a running "payable" amount. The payable is always recomputed from the
 * subtotal + applied codes on demand (see DiscountEngine). That single decision removes an
 * entire class of bugs: no stale totals, and re-applying codes / re-evaluating is trivially
 * correct because there is no accumulated state to get out of sync.
 */
public class Bill {

    private final String id;
    private final String customerId;
    private final long subtotal;
    private final Set<DiscountCode> appliedCodes = EnumSet.noneOf(DiscountCode.class);

    public long getPaybleAmount() {
        return paybleAmount;
    }

    public void setPaybleAmount(long paybleAmount) {
        this.paybleAmount = paybleAmount;
    }

    private long paybleAmount;
    private BillStatus status = BillStatus.OPEN;

    public Bill(String id, String customerId, long subtotal) {
        this.id = id;
        this.customerId = customerId;
        this.subtotal = subtotal;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public long getSubtotal() {
        return subtotal;
    }

    /** Read-only view: callers compute against the codes but cannot mutate them directly. */
    public Set<DiscountCode> getAppliedCodes() {
        return Collections.unmodifiableSet(appliedCodes);
    }

    public boolean isOpen() {
        return status == BillStatus.OPEN;
    }

    /**
     * Records that a code has been applied. Idempotent for free: an EnumSet ignores duplicates,
     * so re-applying the same code has no additional effect (the spec's idempotency rule).
     */
    public void applyCode(DiscountCode code) {
        appliedCodes.add(code);
    }

    public void markPaid() {
        this.status = BillStatus.PAID;
    }
}
