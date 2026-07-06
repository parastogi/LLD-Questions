import model.Order;
import model.Restaurant;
import strategy.LowestTotalPriceStrategy;
import strategy.MaxRemainingCapacityStrategy;
import strategy.RestaurantSelector;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class FoodCart {

    // --- Data Stores ---
    private final Map<String, Restaurant> restaurants = new LinkedHashMap<>();
    private final Map<String, Order> orders = new HashMap<>();
    private final Map<String, List<Order>> dispatchedOrdersByRestaurant = new HashMap<>();
    private final Map<String, Map<String, Integer>> itemCountsByRestaurant = new HashMap<>();

    // Registry Pattern: name → strategy instance (avoids if-else for strategy lookup)
    private final Map<String, RestaurantSelector> strategyRegistry = new HashMap<>();

    // Registry Pattern: command type → handler method (avoids switch in executeCommand)
    private final Map<String, Function<String[], String>> commandHandlers = new HashMap<>();

    public FoodCart() {
        strategyRegistry.put("LOWEST_TOTAL_PRICE", new LowestTotalPriceStrategy());
        strategyRegistry.put("MAX_REMAINING_CAPACITY", new MaxRemainingCapacityStrategy());

        commandHandlers.put("ADD_RESTAURANT", this::handleAddRestaurant);
        commandHandlers.put("UPDATE_MENU", this::handleUpdateMenu);
        commandHandlers.put("PLACE_ORDER", this::handlePlaceOrder);
        commandHandlers.put("DISPATCH_ORDER", this::handleDispatchOrder);
    }

    // -----------------------------------------------------------------------
    // 1. processCommands
    // -----------------------------------------------------------------------

        public List<String> processCommands(List<String> commands) {
        int n = commands.size();
        String[] results = new String[n];

        // Pair each command with its original index; sort stably by timestamp.
        // Using long[] to handle timestamps up to 10^12.
        List<long[]> indexed = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            long ts = Long.parseLong(commands.get(i).split("\\|")[0]);
            indexed.add(new long[]{i, ts});
        }

        // Java's List.sort is stable → same-timestamp commands preserve input order
        indexed.sort(Comparator.comparingLong(a -> a[1]));

        for (long[] entry : indexed) {
            int originalIdx = (int) entry[0];
            results[originalIdx] = executeCommand(commands.get(originalIdx));
        }

        return Arrays.asList(results);
    }

    private String executeCommand(String command) {
        String[] parts = command.split("\\|");
        Function<String[], String> handler = commandHandlers.get(parts[1]);
        return handler != null ? handler.apply(parts) : "UNKNOWN_COMMAND";
    }

    // -----------------------------------------------------------------------
    // Command Handlers
    // -----------------------------------------------------------------------

    // A) ADD_RESTAURANT: timestamp|ADD_RESTAURANT|restaurantId|capacity|menu
    private String handleAddRestaurant(String[] parts) {
        String restaurantId = parts[2];
        if (restaurants.containsKey(restaurantId)) {
            return "RESTAURANT_ALREADY_EXISTS";
        }
        int capacity = Integer.parseInt(parts[3]);
        Map<String, Integer> menu = parseMenu(parts[4]);
        restaurants.put(restaurantId, new Restaurant(restaurantId, capacity, menu));
        return "OK";
    }

    // B) UPDATE_MENU: timestamp|UPDATE_MENU|restaurantId|menuUpdates
    private String handleUpdateMenu(String[] parts) {
        Restaurant restaurant = restaurants.get(parts[2]);
        if (restaurant == null) {
            return "RESTAURANT_NOT_FOUND";
        }
        parseMenu(parts[3]).forEach((item, price) -> {
            if (price >= 0) {
                restaurant.menu.put(item, price);
            } else {
                restaurant.menu.remove(item);
            }
        });
        return "OK";
    }

    // C) PLACE_ORDER: timestamp|PLACE_ORDER|orderId|customerId|strategy|items
    private String handlePlaceOrder(String[] parts) {
        String orderId    = parts[2];
        String customerId = parts[3];
        String strategyName = parts[4];
        List<String> items  = Arrays.asList(parts[5].split(","));
        long timestamp      = Long.parseLong(parts[0]);

        RestaurantSelector selector = strategyRegistry.get(strategyName);
        if (selector == null) {
            return "INVALID_STRATEGY";
        }

        List<Restaurant> candidates = restaurants.values().stream()
            .filter(r -> r.hasAllItems(items) && r.hasCapacity())
            .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            return "REJECTED";
        }

        Restaurant selected = selector.select(candidates, items);
        selected.openOrdersCount++;
        orders.put(orderId, new Order(orderId, customerId, selected.restaurantId, items, timestamp));
        return "ACCEPTED";
    }

    // D) DISPATCH_ORDER: timestamp|DISPATCH_ORDER|orderId
    private String handleDispatchOrder(String[] parts) {
        String orderId = parts[2];
        long timestamp = Long.parseLong(parts[0]);

        Order order = orders.get(orderId);
        if (order == null)      return "INVALID_ORDER";
        if (order.dispatched)   return "ALREADY_DISPATCHED";

        order.dispatched = true;
        order.dispatchTimestamp = timestamp;

        // Free the capacity slot
        restaurants.get(order.restaurantId).openOrdersCount--;

        // Record dispatched order (insertion order = dispatch order)
        dispatchedOrdersByRestaurant
            .computeIfAbsent(order.restaurantId, k -> new ArrayList<>())
            .add(order);

        // Increment per-restaurant item counts
        Map<String, Integer> itemCounts =
            itemCountsByRestaurant.computeIfAbsent(order.restaurantId, k -> new HashMap<>());
        order.items.forEach(item -> itemCounts.merge(item, 1, Integer::sum));

        return "DISPATCHED";
    }

    // -----------------------------------------------------------------------
    // 2. getRestaurantItemCounts
    // -----------------------------------------------------------------------

    public List<String> getRestaurantItemCounts() {
        List<String> result = new ArrayList<>();
        itemCountsByRestaurant.forEach((restaurantId, itemCounts) ->
            itemCounts.forEach((item, count) ->
                result.add(restaurantId + "|" + item + "|" + count)));
        result.sort(Comparator.naturalOrder()); // lexicographic ascending
        return result;
    }

    // -----------------------------------------------------------------------
    // 3. getDispatchedOrders
    // -----------------------------------------------------------------------

    public List<String> getDispatchedOrders(String restaurantId) {
        return dispatchedOrdersByRestaurant
            .getOrDefault(restaurantId, Collections.emptyList())
            .stream()
            .map(o -> o.dispatchTimestamp + "|" + o.orderId + "|" + o.customerId + "|"
                    + String.join(",", o.items))
            .collect(Collectors.toList());
    }

    // -----------------------------------------------------------------------
    // Helpers
    // -----------------------------------------------------------------------

    // Parses "item:price,item:price,..." — item names never contain ':' per spec
    private Map<String, Integer> parseMenu(String menuStr) {
        Map<String, Integer> menu = new HashMap<>();
        for (String entry : menuStr.split(",")) {
            String[] kv = entry.split(":");
            menu.put(kv[0], Integer.parseInt(kv[1]));
        }
        return menu;
    }
}
