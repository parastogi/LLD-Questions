package org.lld;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.lld.entities.Order;
import org.lld.entities.Restaurant;

import java.util.Map;

@Data
@AllArgsConstructor
public class FoodCartContext {
    Map<String, Restaurant> restaurantMap;
    Map<String, Order> orderMap;
}
