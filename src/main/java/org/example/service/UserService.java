package org.example.service;

import org.example.dto.UserDto;
import org.example.exception.UserNotFoundException;
import org.example.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final AtomicLong userIdCounter = new AtomicLong(0);

    public UserService(UserRepository userRepo) {
        this.userRepository = userRepo;
    }

    public UserDto getUserById(Long userId) {
        return userRepository.findUserById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }

    public UserDto getUserByUsername(String username) {
        return userRepository.findUserByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
    }

    public UserDto createUser(String username, String password) {
        UserDto user = new UserDto(userIdCounter.incrementAndGet(), username, password);
        userRepository.save(user);

        return user;
    }
}
