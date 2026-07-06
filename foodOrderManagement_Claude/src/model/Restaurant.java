package model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Restaurant {

    public final String restaurantId;
    public final int capacity;
    public final Map<String, Integer> menu; // item -> price (mutable for UPDATE_MENU)
    public int openOrdersCount;

    public Restaurant(String restaurantId, int capacity, Map<String, Integer> menu) {
        this.restaurantId = restaurantId;
        this.capacity = capacity;
        this.menu = new HashMap<>(menu);
        this.openOrdersCount = 0;
    }

    public boolean hasAllItems(List<String> items) {
        return menu.keySet().containsAll(items);
    }

    public boolean hasCapacity() {
        return openOrdersCount < capacity;
    }

    public int remainingCapacity() {
        return capacity - openOrdersCount;
    }

    // Total price for the requested items at this restaurant
    public int totalPrice(List<String> items) {
        return items.stream().mapToInt(item -> menu.getOrDefault(item, 0)).sum();
    }
}
