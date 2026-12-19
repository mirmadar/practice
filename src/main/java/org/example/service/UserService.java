package org.example.service;

import org.example.exception.UserNotFoundException;
import org.example.model.User;
import org.example.repo.UserRepo;

import java.util.concurrent.atomic.AtomicLong;

public class UserService {
    private final UserRepo userRepo;
    private final AtomicLong userIdCounter = new AtomicLong(0);

    public UserService(UserRepo userRepo) {
        this.userRepo = userRepo;
    }

    public User getUser(Long userId) {
        return userRepo.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("user not found"));
    }

    public User createUser(String username) {
        User user = new User(userIdCounter.incrementAndGet(), username);
        userRepo.save(user);

        return user;
    }
}
