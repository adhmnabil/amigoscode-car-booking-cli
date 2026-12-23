package com.adhmnabil.user;

import java.util.UUID;

public interface UserDao {
    User[] getUsers();

    User findById(UUID id);
}
