package org.lld.entities;

import lombok.Builder;

@Builder
public class DispatchCommand extends Command{
    private String orderId;

    public DispatchCommand(long timeStamp) {
        super(timeStamp);
    }


    @Override
    public String executeCommand() {
        return "";
    }
}
