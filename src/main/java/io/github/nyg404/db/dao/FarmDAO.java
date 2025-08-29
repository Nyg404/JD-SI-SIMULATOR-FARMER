package io.github.nyg404.db.dao;

import io.github.nyg404.db.model.FarmEntity;
import io.github.nyg404.db.model.UserEntity;

import java.util.List;
import java.util.UUID;

public interface FarmDAO {
    FarmEntity getFarmById(UUID id);
    FarmEntity getFarmByOwnerIdAndChatId(long ownerId, String chatId);
    void saveFarm(FarmEntity farm, long ownerId);
    void addMember(UUID farmId, UserEntity user, String role);
    void removeMember(UUID farmId, long userId);
    List<UserEntity> getMembers(UUID farmId);
}