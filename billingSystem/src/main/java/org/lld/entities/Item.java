package org.lld.entities;

/**
 * An immutable cart line. Modelled as a record because it is a pure value object with no
 * identity or mutable state.
 *
 * Money is a {@code long}: a single line can reach 1e9 (price) * 1e6 (qty) = 1e15, which
 * overflows {@code int} immediately, and floating point must never be used for currency.
 */
public record Item(String name, long unitPrice, long quantity) {

    public long subtotal() {
        return unitPrice * quantity;
    }

    /**
     * Parses the wire format {@code "itemName|unitPrice|quantity"}.
     *
     * Throws {@link IllegalArgumentException} (which includes NumberFormatException) on any
     * contract violation so the caller can translate a bad line into the "ERROR" sentinel.
     * We split with a literal-escaped pipe and a -1 limit so trailing empties like
     * {@code "pen|10|"} are caught instead of silently dropped.
     */
    public static Item parse(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("null cart item");
        }
        String[] parts = raw.split("\\|", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Malformed cart item (expected name|price|qty): " + raw);
        }
        String name = parts[0];
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Empty item name: " + raw);
        }
        long unitPrice = Long.parseLong(parts[1].trim());
        long quantity = Long.parseLong(parts[2].trim());
        if (unitPrice < 0) {
            throw new IllegalArgumentException("unitPrice must be >= 0: " + raw);
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be > 0: " + raw);
        }
        return new Item(name, unitPrice, quantity);
    }
}
