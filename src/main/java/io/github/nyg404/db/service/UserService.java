package io.github.nyg404.db.service;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.LoadingCache;
import io.github.nyg404.db.dao.UserDAO;
import io.github.nyg404.db.model.UserEntity;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.TimeUnit;

@Slf4j
public class UserService {
    private final UserDAO userDAO;
    private final LoadingCache<Long, UserEntity> cache;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
        this.cache = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(20, TimeUnit.SECONDS)
                .build(userDAO::getUserById);
    }

    public UserEntity getUserById(long id) {
        log.debug("Получение пользователя из кэша или БД по ID: {}", id);
        return cache.get(id);
    }

    public void test(long id) {
        log.debug("Регистрация аккаунта для пользователя: {}", id);
        userDAO.registerAccount(id);
        UserEntity user = userDAO.getUserById(id); // Загружаем актуального пользователя из БД
        if (user != null) {
            cache.put(id, user); // Обновляем кэш
            log.debug("Пользователь {} зарегистрирован и добавлен в кэш", id);
        } else {
            log.error("Пользователь с ID {} не найден после регистрации", id);
        }
    }

    public int getLevel(long id) {
        UserEntity user = getUserById(id);
        int level = user != null ? user.getLevel() : -1;
        log.debug("Уровень пользователя {}: {}", id, level);
        return level;
    }

    public void addLevel(long id) {
        log.debug("Добавление уровня пользователю: {}", id);
        UserEntity user = userDAO.getUserById(id); // Загружаем из БД для актуальности
        if (user == null) {
            log.warn("Пользователь с ID {} не найден", id);
            return;
        }

        user.setLevel(user.getLevel() + 1);
        user.setRequiredXp(calculateRequiredXp(user.getLevel()));
        userDAO.updateUser(user);
        cache.put(id, userDAO.getUserById(id)); // Обновляем кэш из БД
        log.debug("Уровень пользователя {} увеличен до {}", id, user.getLevel());
    }

    public void decreaseLevel(long id, int levels) {
        log.debug("Уменьшение уровня пользователя {} на {}", id, levels);
        UserEntity user = userDAO.getUserById(id); // Загружаем из БД
        if (user == null) {
            log.warn("Пользователь с ID {} не найден", id);
            return;
        }

        int newLevel = Math.max(1, user.getLevel() - levels);
        user.setLevel(newLevel);
        user.setRequiredXp(calculateRequiredXp(newLevel));

        if (user.getCurrentXp() > user.getRequiredXp()) {
            user.setCurrentXp(user.getRequiredXp());
        }

        userDAO.updateUser(user);
        cache.put(id, userDAO.getUserById(id)); // Обновляем кэш из БД
        log.debug("Уровень пользователя {} уменьшен до {}", id, newLevel);
    }

    public void addXp(long id, int xp) {
        log.debug("Добавление {} XP пользователю {}", xp, id);
        UserEntity user = userDAO.getUserById(id); // Загружаем из БД
        if (user == null) {
            log.warn("Пользователь с ID {} не найден", id);
            return;
        }

        user.setCurrentXp(user.getCurrentXp() + xp);

        while (user.getCurrentXp() >= user.getRequiredXp()) {
            user.setCurrentXp(user.getCurrentXp() - user.getRequiredXp());
            user.setLevel(user.getLevel() + 1);
            user.setRequiredXp(calculateRequiredXp(user.getLevel()));
        }

        userDAO.updateUser(user);
        cache.put(id, userDAO.getUserById(id)); // Обновляем кэш из БД
        log.debug("XP пользователя {} обновлено, текущий уровень: {}", id, user.getLevel());
    }

    public void flushCacheToDb() {
        log.debug("Сброс кэша пользователей в БД");
        cache.asMap().values().forEach(user -> {
            userDAO.updateUser(user);
            log.debug("Пользователь {} сохранён в БД", user.getId());
        });
    }

    private int calculateRequiredXp(int level) {
        return 100 + (level - 1) * 50;
    }
}