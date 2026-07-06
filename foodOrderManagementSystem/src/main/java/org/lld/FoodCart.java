package org.lld;

import java.util.List;

public interface FoodCart {
    List<String> processCommands(List<String> commands);
    List<String> getRestaurantItemCounts();
    List<String> getDispatchedOrders(String restaurantId);
}
