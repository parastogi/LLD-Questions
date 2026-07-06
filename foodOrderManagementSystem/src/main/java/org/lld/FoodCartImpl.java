package org.lld;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.lld.entities.Order;
import org.lld.entities.Restaurant;

import java.util.*;

public class FoodCartImpl implements FoodCart{
    private FoodCartContext foodCartContext;
    private CommandExecutor commandExecutor;

    public FoodCartImpl() {
        foodCartContext = new FoodCartContext(new HashMap<>(), new HashMap<>());
        commandExecutor = new CommandExecutor(foodCartContext);
    }

    @Override
    public List<String> processCommands(List<String> commands) {
        /*
        1. time sort and maintain index
        2. call each actions based on command
        3. create result list w.r.t command size
        4. add the response at the current index of result
        5. return result
         */

        PriorityQueue<Pair<Long, Integer>> heap = new PriorityQueue<>((a,b) -> {
            if(Objects.equals(a.getKey(), b.getKey())){
                return a.getValue() - b.getValue();
            }
            return (int) (a.getKey() - b.getKey());
        });
        int index = 0;
        for (int i = 0 ; i < commands.size(); i++) {
            heap.offer(ImmutablePair.of(Long.parseLong(commands.get(i).split("//|")[0]), i));
        }

        String[] resultArr = new String[commands.size()];
        while( !heap.isEmpty() ) {
            Pair<Long, Integer> poll = heap.poll();
            String result = commandExecutor.executeCommand(commands.get(poll.getValue()));
            resultArr[poll.getValue()] = result;
        }

        return Arrays.asList(resultArr);
    }

    @Override
    public List<String> getRestaurantItemCounts() {
        return List.of();
    }

    @Override
    public List<String> getDispatchedOrders(String restaurantId) {
        return List.of();
    }
}
