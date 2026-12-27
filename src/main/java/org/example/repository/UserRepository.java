package org.example.repository;

import org.example.dto.UserDto;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepository {
    private final Map<Long, UserDto> users = new HashMap<>();

    public Optional<UserDto> findUserById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<UserDto> findUserByUsername(String username) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }

    public void save(UserDto user) {
        users.put(user.getId(), user);
    }
}
