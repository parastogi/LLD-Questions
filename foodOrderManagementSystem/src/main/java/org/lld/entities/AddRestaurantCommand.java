package org.lld.entities;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.lld.FoodCartContext;

import java.util.HashMap;
import java.util.Map;

@Data
@Builder
public class AddRestaurantCommand extends Command {

    private String restaurantId;
    private Integer capacity;
    private String menu;
    private final String RESTAURANT_ALREADY_EXISTS = "RESTAURANT_ALREADY_EXISTS";
    private final String OK ="OK";

    @Override
    public String executeCommand() {
        if (foodCartContext.getRestaurantMap().containsKey(restaurantId)) {
            return RESTAURANT_ALREADY_EXISTS;
        }
        Restaurant.RestaurantBuilder restaurantBuilder = Restaurant.builder().id(restaurantId).capacity(capacity).openCapacity(capacity);
        Map<String, Float> menue = new HashMap<>();
        String[] splitArr = menu.split(",");
        for(String splitItem : splitArr) {
            menue.put(splitItem.split(":")[0], Float.parseFloat(splitItem.split(":")[1]));
        }
        Restaurant restaurant = restaurantBuilder.menuPriceMapper(menue).build();
        foodCartContext.getRestaurantMap().put(restaurantId, restaurant);
        return OK;
    }
}
