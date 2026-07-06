package org.lld.entities;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlaceOrderCommand extends Command {
    private String orderId;
    private String customerId;
    private RestaurantSelectionStrategy strategy;
    private String items;

    public PlaceOrderCommand(long timeStamp) {
        super(timeStamp);
    }

    @Override
    public String executeCommand() {
        return "";
    }
}
