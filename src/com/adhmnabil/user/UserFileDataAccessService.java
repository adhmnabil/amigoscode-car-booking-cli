package com.adhmnabil.user;

import com.adhmnabil.file.CsvFile;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;

public class UserFileDataAccessService implements UserDao {
    private final User[] users;

    public UserFileDataAccessService(String filePath) {
        Path path = Path.of(filePath);
        String[] rows = CsvFile.readRows(path);
        users = new User[rows.length];
        for (int i = 0; i < rows.length; i++) {
            users[i] = parse(rows[i], path);
        }
    }

    @Override
    public User[] getUsers() {
        return Arrays.copyOf(users, users.length);
    }

    @Override
    public User findUserById(UUID userId) {
        for (User user : users) {
            if (user.getId().equals(userId)) {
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
