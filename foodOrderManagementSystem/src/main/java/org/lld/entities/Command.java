package org.lld.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.lld.FoodCartContext;

@Data
@Builder
@AllArgsConstructor
public abstract class Command {
    protected FoodCartContext foodCartContext;

    private long timeStamp;
//    private CommandType commandType;

    public abstract String executeCommand();
}

