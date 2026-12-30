package com.adhmnabil.user;

import com.github.javafaker.Faker;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public class UserFakerDataAccessService implements UserDao {
    private final List<User> users;

    public UserFakerDataAccessService(Faker faker, int count) {
        users = Stream.generate(() -> new User(UUID.randomUUID(), faker.name().firstName()))
                .limit(count)
                .toList();
    }

    @Override
    public List<User> getUsers() {
        return users;
    }

    @Override
    public User findUserById(UUID userId) {
        return users.stream()
                .filter(user -> user.getId().equals(userId))
                .findFirst()
                .orElse(null);
    }
}
