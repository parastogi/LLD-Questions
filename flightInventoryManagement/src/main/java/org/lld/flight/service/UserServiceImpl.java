package org.lld.flight.service;

import org.lld.flight.model.User;
import org.lld.flight.repository.UserRepository;

public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void addUser(String uid, String name, double fund) {
        User user = new User(uid, name, fund);
        userRepository.save(user);
    }
}
