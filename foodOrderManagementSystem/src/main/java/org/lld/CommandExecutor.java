package org.lld;

import lombok.AllArgsConstructor;
import org.lld.entities.*;

@AllArgsConstructor
public class CommandExecutor {
    private FoodCartContext foodCartContext;

    public String executeCommand(String inputCommand) {
        String[] commandArr = inputCommand.split("//|");
        Command command = getCommand(commandArr);
        command.setFoodCartContext(foodCartContext);
        String result = command.executeCommand();
        return result;
    }

    private Command getCommand(String[] commandArr) {
//        Command.CommandBuilder builder = Command.builder();
        CommandType commandType = CommandType.valueOf(commandArr[1]);
        Command command = null;
//        builder.commandType(commandType).timeStamp(Long.parseLong(commandArr[0]));// handle error

        switch(commandType){
            case CommandType.ADD_RESTAURANT -> {
                command = AddRestaurantCommand.builder().restaurantId(commandArr[2]).capacity(Integer.parseInt(commandArr[3])).menu(commandArr[4]).build();
                break;
            }
            case CommandType.PLACE_ORDER -> {
                RestaurantSelectionStrategy strategy = getStrategy(commandArr[4]);
                command = PlaceOrderCommand.builder().orderId(commandArr[2]).customerId(commandArr[3]).strategy(strategy).items(commandArr[5]).build();
                break;
            }
            case CommandType.UPDATE_MENU -> {
                command = UpdateMenuCommand.builder().restaurantId(commandArr[2]).menuUpdates(commandArr[3]).build();
                break;
            }
            case CommandType.DISPATCH_ORDER -> {
                 command =  DispatchCommand.builder().orderId(commandArr[2]).build();
                break;
            }
            default -> {

            }
        }

        return command;
    }
}
