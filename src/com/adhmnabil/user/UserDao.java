package com.adhmnabil.user;

import com.adhmnabil.file.CsvFile;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

public class UserDao {
    private static final Path DEFAULT_PATH = Path.of("data", "users.csv");

    private final User[] users;

    public UserDao() {
        this(DEFAULT_PATH);
    }

    public UserDao(Path path) {
        String[] rows = CsvFile.readRows(path);
        users = new User[rows.length];
        for (int i = 0; i < rows.length; i++) {
            users[i] = parse(rows[i], path);
        }
    }

    public User[] getUsers() {
        return Arrays.copyOf(users, users.length);
    }

    public User findById(UUID id) {
        for (User user : users) {
            if (user.getId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    private static User parse(String row, Path path) {
        String[] values = row.split(",", -1);
        if (values.length != 2) {
            throw new IllegalStateException("Invalid row in %s: %s".formatted(path, row));
        }
        try {
            return new User(UUID.fromString(values[0].trim()), values[1].trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (%s)".formatted(path, row, e.getMessage()), e);
        }
    }
}
