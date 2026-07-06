package org.lld.flight.service;

import org.lld.flight.exception.DuplicateUserException;
import org.lld.flight.exception.UserNotFoundException;
import org.lld.flight.model.User;
import org.lld.flight.repository.UserRepository;

import java.math.BigDecimal;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User addUser(String userId, String name, BigDecimal funds) {
        if (userRepository.existsById(userId)) {
            throw new DuplicateUserException(userId);
        }
        User user = new User(userId, name, funds);
        userRepository.save(user);
        return user;
    }

    @Override
    public User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }
}
