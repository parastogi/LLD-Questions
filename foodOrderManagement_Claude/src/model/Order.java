package model;

import java.util.List;

public class Order {

    public final String orderId;
    public final String customerId;
    public final String restaurantId;
    public final List<String> items;
    public final long placedTimestamp;

    public boolean dispatched;
    public long dispatchTimestamp;

    public Order(String orderId, String customerId, String restaurantId,
                 List<String> items, long placedTimestamp) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.items = items;
        this.placedTimestamp = placedTimestamp;
        this.dispatched = false;
    }
}
