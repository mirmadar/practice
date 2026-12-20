package org.example.service;

import org.example.exception.UserNotFoundException;
import org.example.model.UserDto;
import org.example.repository.UserRepository;

import java.util.concurrent.atomic.AtomicLong;

public class UserService {
    private final UserRepository userRepository;
    private final AtomicLong userIdCounter = new AtomicLong(0);

    public UserService(UserRepository userRepo) {
        this.userRepository = userRepo;
    }

    public UserDto getUser(Long userId) {
        return userRepository.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException("user not found"));
    }

    public UserDto createUser(String username) {
        UserDto user = new UserDto(userIdCounter.incrementAndGet(), username);
        userRepository.save(user);

        return user;
    }
}
