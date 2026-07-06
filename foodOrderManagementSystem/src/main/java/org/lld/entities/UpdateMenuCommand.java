package org.lld.entities;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UpdateMenuCommand extends Command {
    private String restaurantId;
    private String menuUpdates;

    public UpdateMenuCommand(long timeStamp) {
        super(timeStamp);
    }

    @Override
    public String executeCommand() {
        return "";
    }
}
