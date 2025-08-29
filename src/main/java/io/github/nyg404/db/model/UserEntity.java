package io.github.nyg404.db.model;

import lombok.Data;

@Data
public class UserEntity {
    private final long id;
    private int level;
    private int currentXp;
    private int requiredXp;

    public UserEntity(long id){
        this.id = id;
    }
}
