import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        testExample1();
        testExample2();
        testExample3();
    }

    // -------------------------------------------------------------------
    // Example 1: Commands given in random timestamp order
    // Expected: ACCEPTED, OK, OK, ACCEPTED, DISPATCHED, OK, ACCEPTED
    // -------------------------------------------------------------------
    static void testExample1() {
        System.out.println("=== Example 1: processCommands ===");
        FoodCart foodCart = new FoodCart();
        List<String> commands = Arrays.asList(
            "200|PLACE_ORDER|O1|C1|LOWEST_TOTAL_PRICE|burger,pizza",
            "100|ADD_RESTAURANT|R1|2|burger:120,pizza:200",
            "150|ADD_RESTAURANT|R2|1|burger:110,pizza:220",
            "210|PLACE_ORDER|O2|C2|LOWEST_TOTAL_PRICE|burger",
            "220|DISPATCH_ORDER|O1",
            "205|UPDATE_MENU|R2|pizza:180",
            "230|PLACE_ORDER|O3|C3|LOWEST_TOTAL_PRICE|pizza"
        );

        List<String> expected = Arrays.asList(
            "ACCEPTED", "OK", "OK", "ACCEPTED", "DISPATCHED", "OK", "ACCEPTED"
        );

        List<String> results = foodCart.processCommands(commands);
        printAndVerify(results, expected);
    }

    // -------------------------------------------------------------------
    // Example 2: getRestaurantItemCounts
    // Expected: R1|burger|1, R1|pizza|1
    // -------------------------------------------------------------------
    static void testExample2() {
        System.out.println("\n=== Example 2: getRestaurantItemCounts ===");
        FoodCart foodCart = new FoodCart();
        foodCart.processCommands(Arrays.asList(
            "200|PLACE_ORDER|O1|C1|LOWEST_TOTAL_PRICE|burger,pizza",
            "100|ADD_RESTAURANT|R1|2|burger:120,pizza:200",
            "150|ADD_RESTAURANT|R2|1|burger:110,pizza:220",
            "210|PLACE_ORDER|O2|C2|LOWEST_TOTAL_PRICE|burger",
            "220|DISPATCH_ORDER|O1",
            "205|UPDATE_MENU|R2|pizza:180",
            "230|PLACE_ORDER|O3|C3|LOWEST_TOTAL_PRICE|pizza"
        ));

        List<String> expected = Arrays.asList("R1|burger|1", "R1|pizza|1");
        List<String> results  = foodCart.getRestaurantItemCounts();
        printAndVerify(results, expected);
    }

    // -------------------------------------------------------------------
    // Example 3: getDispatchedOrders
    // Expected: 220|O1|C1|burger,pizza
    // -------------------------------------------------------------------
    static void testExample3() {
        System.out.println("\n=== Example 3: getDispatchedOrders(R1) ===");
        FoodCart foodCart = new FoodCart();
        foodCart.processCommands(Arrays.asList(
            "200|PLACE_ORDER|O1|C1|LOWEST_TOTAL_PRICE|burger,pizza",
            "100|ADD_RESTAURANT|R1|2|burger:120,pizza:200",
            "150|ADD_RESTAURANT|R2|1|burger:110,pizza:220",
            "210|PLACE_ORDER|O2|C2|LOWEST_TOTAL_PRICE|burger",
            "220|DISPATCH_ORDER|O1",
            "205|UPDATE_MENU|R2|pizza:180",
            "230|PLACE_ORDER|O3|C3|LOWEST_TOTAL_PRICE|pizza"
        ));

        List<String> expected = Arrays.asList("220|O1|C1|burger,pizza");
        List<String> results  = foodCart.getDispatchedOrders("R1");
        printAndVerify(results, expected);
    }

    static void printAndVerify(List<String> actual, List<String> expected) {
        for (int i = 0; i < actual.size(); i++) {
            String status = actual.get(i).equals(expected.get(i)) ? "PASS" : "FAIL";
            System.out.printf("  [%s] actual=%-25s expected=%s%n",
                status, actual.get(i), expected.get(i));
        }
    }
}
