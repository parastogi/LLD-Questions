package org.lld.flight.repository;

import org.lld.flight.exception.UserAlreadyExistException;
import org.lld.flight.model.User;

import java.util.HashMap;
import java.util.Map;

public class UserRepositoryImpl implements UserRepository{

    Map<String, User> userById = new HashMap<>();
    @Override
    public void save(User user) {
        if (userById.containsKey(user.getId())) {
            throw new UserAlreadyExistException();
        } else {
            userById.put(user.getId(), user);
        }
    }
}
