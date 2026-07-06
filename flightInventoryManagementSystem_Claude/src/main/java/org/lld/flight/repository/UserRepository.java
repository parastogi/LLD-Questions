package org.lld.flight.repository;

import org.lld.flight.model.User;

import java.util.Optional;

public interface UserRepository {

    void save(User user);

    Optional<User> findById(String userId);

    boolean existsById(String userId);
}
