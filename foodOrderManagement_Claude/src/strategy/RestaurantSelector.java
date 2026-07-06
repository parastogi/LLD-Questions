package strategy;

import model.Restaurant;
import java.util.List;

// Strategy Pattern: defines the interface for restaurant selection algorithms
public interface RestaurantSelector {
    Restaurant select(List<Restaurant> candidates, List<String> items);
}
