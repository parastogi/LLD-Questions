package org.lld.flight.service;

import org.lld.flight.model.User;

import java.math.BigDecimal;

public interface UserService {
    User addUser(String userId, String name, BigDecimal funds);

    User getUser(String userId);
}
