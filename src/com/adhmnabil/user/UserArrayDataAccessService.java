package com.adhmnabil.user;

import java.util.Arrays;
import java.util.UUID;

public class UserArrayDataAccessService implements UserDao {
    private static final User[] USERS = {
            new User(UUID.fromString("b13bc66a-a25f-48ab-9458-030026e1a4a5"), "Adhm"),
            new User(UUID.fromString("38c91444-b8c4-456a-9e77-adf229d517fe"), "marwan"),
            new User(UUID.fromString("79ed04c6-71b4-475c-9af4-07c7b4c02ba1"), "Mohamed")
    };

    @Override
    public User[] getUsers() {
        return Arrays.copyOf(USERS, USERS.length);
    }

    @Override
    public User findUserById(UUID userId) {
        for (User user : USERS) {
            if (user.getId().equals(userId)) {
                return user;
            }
        }
        return null;
    }
}
