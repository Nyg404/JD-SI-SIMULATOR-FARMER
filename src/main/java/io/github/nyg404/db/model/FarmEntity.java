package io.github.nyg404.db.model;

import io.github.nyg404.farm.FarmModules;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class FarmEntity {
    private final UUID id;
    private final String chatId;
    private UserEntity owner;
    private List<UserEntity> members;
    private FarmModules modules;

    public FarmEntity(UUID id, String chatId) {
        this.id = id;
        this.chatId = chatId;
    }
}