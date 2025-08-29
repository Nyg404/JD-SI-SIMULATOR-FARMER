package io.github.nyg404.db.service;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import io.github.nyg404.db.dao.FarmDAO;
import io.github.nyg404.db.model.FarmEntity;
import io.github.nyg404.db.model.UserEntity;
import io.github.nyg404.farmenum.AnimalsType;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
public class FarmService {
    private final FarmDAO farmDAO;
    private final LoadingCache<UUID, FarmEntity> cache;

    public FarmService(FarmDAO farmDao) {
        this.farmDAO = farmDao;
        this.cache = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(30, TimeUnit.MINUTES)
                .build(farmDao::getFarmById);
    }

    public FarmEntity getFarm(UUID id) {
        log.debug("Получение фермы из кэша или БД по ID: {}", id);
        return cache.get(id);
    }

    public FarmEntity getFarmByOwnerAndChat(long ownerId, String chatId) {
        log.debug("Получение фермы по ownerId: {} и chatId: {}", ownerId, chatId);
        FarmEntity farm = farmDAO.getFarmByOwnerIdAndChatId(ownerId, chatId);
        if (farm != null) {
            log.debug("Ферма найдена, обновление кэша: {}", farm.getId());
            cache.put(farm.getId(), farm);
        }
        return farm;
    }

    public void createFarm(UUID id, String chatId, UserEntity owner) {
        log.debug("Создание новой фермы с ID: {}, chatId: {}, ownerId: {}", id, chatId, owner.getId());
        FarmEntity farm = new FarmEntity(id, chatId);
        farm.setOwner(owner);
        farm.setModules(new io.github.nyg404.farm.FarmModules());
        farmDAO.saveFarm(farm, owner.getId());
        cache.put(id, farm);
        log.debug("Ферма создана и добавлена в кэш: {}", id);
    }

    public void addMember(UUID farmId, UserEntity user) {
        log.debug("Добавление пользователя {} в ферму {}", user.getId(), farmId);
        farmDAO.addMember(farmId, user, "member");
        FarmEntity farm = farmDAO.getFarmById(farmId); // Загружаем актуальную ферму из БД
        if (farm != null) {
            cache.put(farmId, farm); // Обновляем кэш
            log.debug("Пользователь добавлен, кэш обновлён: {}", farmId);
        } else {
            log.error("Ферма с ID {} не найдена после добавления пользователя", farmId);
        }
    }

    public void removeMember(UUID farmId, long userId) {
        log.debug("Удаление пользователя {} из фермы {}", userId, farmId);
        farmDAO.removeMember(farmId, userId);
        FarmEntity farm = farmDAO.getFarmById(farmId); // Загружаем актуальную ферму из БД
        if (farm != null) {
            cache.put(farmId, farm); // Обновляем кэш
            log.debug("Пользователь удалён, кэш обновлён: {}", farmId);
        } else {
            log.error("Ферма с ID {} не найдена после удаления пользователя", farmId);
        }
    }

    public void addAnimal(FarmEntity farm, AnimalsType type, int count) {
        log.debug("Добавляем {} {} на ферму {}", count, type, farm.getId());
        farm.getModules().getAnimals().add(type, count);
        farmDAO.saveFarm(farm, farm.getOwner().getId());
        cache.put(farm.getId(), farmDAO.getFarmById(farm.getId())); // Обновляем кэш из БД
        log.debug("Ферма после добавления: {}", farm.getModules().getAnimals().getCount(type));
    }

    public void setAnimal(FarmEntity farm, AnimalsType type, int count) {
        log.debug("Устанавливаем {} {} на ферму {}", count, type, farm.getId());
        farm.getModules().getAnimals().set(type, count);
        farmDAO.saveFarm(farm, farm.getOwner().getId());
        cache.put(farm.getId(), farmDAO.getFarmById(farm.getId())); // Обновляем кэш из БД
        log.debug("Ферма после установки: {}", farm.getModules().getAnimals().getCount(type));
    }

    public void removeAnimal(FarmEntity farm, AnimalsType type, int count) {
        log.debug("Удаляем {} {} с фермы {}", count, type, farm.getId());
        farm.getModules().getAnimals().remove(type, count);
        farmDAO.saveFarm(farm, farm.getOwner().getId());
        cache.put(farm.getId(), farmDAO.getFarmById(farm.getId())); // Обновляем кэш из БД
        log.debug("Ферма после удаления: {}", farm.getModules().getAnimals().getCount(type));
    }

    public void flushCacheToDb() {
        log.debug("Сброс кэша в БД");
        cache.asMap().values().forEach(farm -> {
            farmDAO.saveFarm(farm, farm.getOwner().getId());
            log.debug("Ферма {} сохранена в БД", farm.getId());
        });
    }
}