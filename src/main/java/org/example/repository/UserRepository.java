package org.example.repository;

import org.example.dto.UserDto;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {
    private final Map<Long, UserDto> users = new ConcurrentHashMap<>();
    private final Map<String, UserDto> idxUserUsername = new ConcurrentHashMap<>();

    public Optional<UserDto> findUserById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public Optional<UserDto> findUserByUsername(String username) {
        return Optional.ofNullable(idxUserUsername.get(username));
    }

    public void save(UserDto user) {
        users.put(user.getId(), user);
        idxUserUsername.put(user.getUsername(), user);
    }

    public void clear() {
        users.clear();
        idxUserUsername.clear();
    }
}
