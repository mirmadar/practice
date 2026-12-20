package org.example.repository;

import org.example.model.UserDto;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserRepository {
    private final Map<Long, UserDto> users = new HashMap<>();

    public Optional<UserDto> findUserById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public void save(UserDto user) {
        users.put(user.getId(), user);
    }
}
