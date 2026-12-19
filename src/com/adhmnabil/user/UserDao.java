package com.adhmnabil.user;

import java.util.UUID;

public class UserDao {
    private static final User[] USERS = {
            new User(UUID.randomUUID(), "Adhm"),
            new User(UUID.randomUUID(), "marwan"),
            new User(UUID.randomUUID(), "Mohamed")
    };

    public User[] getUsers() {
        return USERS;
    }
}
