package io.github.nyg404.db.dao;

import io.github.nyg404.db.model.UserEntity;

public interface UserDAO {
    UserEntity getUserById(long id);
    void updateUser(UserEntity user);
    void registerAccount(long id);
}
