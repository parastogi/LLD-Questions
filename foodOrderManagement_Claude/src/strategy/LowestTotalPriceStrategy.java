package strategy;

import model.Restaurant;
import java.util.Comparator;
import java.util.List;

public class LowestTotalPriceStrategy implements RestaurantSelector {

    @Override
    public Restaurant select(List<Restaurant> candidates, List<String> items) {
        // Primary: lowest total price
        // Tie-break 1: highest remaining capacity (negate for ascending comparator)
        // Tie-break 2: lexicographically smallest restaurantId
        return candidates.stream()
            .min(Comparator
                .comparingInt((Restaurant r) -> r.totalPrice(items))
                .thenComparingInt(r -> -r.remainingCapacity())
                .thenComparing(r -> r.restaurantId))
            .orElse(null);
    }
}
