package com.adhmnabil.user;

import java.util.Arrays;
import java.util.UUID;

public class UserDao {
    private static final String[] NAMES = {"Adhm", "marwan", "Mohamed"};
    private static final User[] USERS = new User[NAMES.length];

    static {
        for (int i = 0; i < NAMES.length; i++) {
            USERS[i] = new User(UUID.randomUUID(), NAMES[i]);
        }
    }

    public User[] getUsers() {
        return Arrays.copyOf(USERS, USERS.length);
    }
}
