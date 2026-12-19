package org.example.repo;

import org.example.model.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class UserRepo {
    private final Map<Long, User> users = new HashMap<>();

    public Optional<User> findUserById(Long id) {
        return Optional.ofNullable(users.get(id));
    }

    public void save(User user) {
        users.put(user.getId(), user);
    }
}
