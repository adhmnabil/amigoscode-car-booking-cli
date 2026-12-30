package com.adhmnabil.user;

import com.adhmnabil.file.CsvFile;

import java.util.List;
import java.util.UUID;

public class UserFileDataAccessService implements UserDao {
    private final List<User> users;

    public UserFileDataAccessService(String resource) {
        users = CsvFile.readRows(resource).stream()
                .map(row -> parse(row, resource))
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

    private static User parse(String row, String resource) {
        List<String> values = CsvFile.splitRow(row);
        if (values.size() != 2) {
            throw new IllegalStateException("Invalid row in %s: %s".formatted(resource, row));
        }
        try {
            return new User(UUID.fromString(values.get(0).trim()), values.get(1).trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (%s)".formatted(resource, row, e.getMessage()), e);
        }
    }
}
