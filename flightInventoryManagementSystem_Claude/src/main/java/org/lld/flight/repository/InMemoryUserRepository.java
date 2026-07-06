package org.lld.flight.repository;

import org.lld.flight.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> usersById = new HashMap<>();

    @Override
    public void save(User user) {
        usersById.put(user.getUserId(), user);
    }

    @Override
    public Optional<User> findById(String userId) {
        return Optional.ofNullable(usersById.get(userId));
    }

    @Override
    public boolean existsById(String userId) {
        return usersById.containsKey(userId);
    }
}
