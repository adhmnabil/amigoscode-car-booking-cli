package com.adhmnabil.user;

import com.adhmnabil.file.CsvFile;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserFileDataAccessService implements UserDao {
    private final List<User> users;

    public UserFileDataAccessService(String filePath) {
        Path path = Path.of(filePath);
        List<User> parsed = new ArrayList<>();
        for (String row : CsvFile.readRows(path)) {
            parsed.add(parse(row, path));
        }
        users = List.copyOf(parsed);
    }

    @Override
    public List<User> getUsers() {
        return users;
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
        List<String> values = CsvFile.splitRow(row);
        if (values.size() != 2) {
            throw new IllegalStateException("Invalid row in %s: %s".formatted(path, row));
        }
        try {
            return new User(UUID.fromString(values.get(0).trim()), values.get(1).trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Invalid row in %s: %s (%s)".formatted(path, row, e.getMessage()), e);
        }
    }
}
