package strategy;

import model.Restaurant;
import java.util.Comparator;
import java.util.List;

public class MaxRemainingCapacityStrategy implements RestaurantSelector {

    @Override
    public Restaurant select(List<Restaurant> candidates, List<String> items) {
        // Primary: highest remaining capacity (negate for ascending comparator)
        // Tie-break 1: lowest total price
        // Tie-break 2: lexicographically smallest restaurantId
        return candidates.stream()
            .min(Comparator
                .comparingInt((Restaurant r) -> -r.remainingCapacity())
                .thenComparingInt(r -> r.totalPrice(items))
                .thenComparing(r -> r.restaurantId))
            .orElse(null);
    }
}
