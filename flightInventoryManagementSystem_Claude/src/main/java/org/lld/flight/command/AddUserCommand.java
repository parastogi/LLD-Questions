package org.lld.flight.command;

import org.lld.flight.model.User;
import org.lld.flight.service.UserService;

import java.math.BigDecimal;

/**
 * AddUser userId name funds
 */
public class AddUserCommand implements Command {

    private final String userId;
    private final String name;
    private final BigDecimal funds;
    private final UserService userService;

    public AddUserCommand(String[] args, UserService userService) {
        this.userId = args[0];
        this.name = args[1];
        this.funds = new BigDecimal(args[2]);
        this.userService = userService;
    }

    @Override
    public void execute() {
        User user = userService.addUser(userId, name, funds);
        System.out.printf("<%s, %s, %s>%n", user.getUserId(), user.getName(), user.getFunds());
    }
}
