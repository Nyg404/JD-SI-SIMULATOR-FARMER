package io.github.nyg404;

import io.github.nyg404.db.DataConnection;
import io.github.nyg404.db.DataExample;
import io.github.nyg404.db.impl.FarmDAOImpl;
import io.github.nyg404.db.impl.UserDAOImpl;
import io.github.nyg404.db.service.FarmService;
import io.github.nyg404.db.service.UserService;
import io.github.nyg404.task.AutoSaver;
import io.github.nyg404.task.MessageDispetcher;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
public class StarterOrDisable {
    private final MessageDispetcher messageDispetcher;
    private final DataConnection dataConnection = DataConnection.getInstance();
    private final FarmDAOImpl farmDAO = new FarmDAOImpl();
    private final UserDAOImpl userDAO = new UserDAOImpl();
    private final FarmService farmService = new FarmService(farmDAO);
    private final UserService userService = new UserService(userDAO);
    private final AutoSaver autoSaver = new AutoSaver(farmService, userService);

    public StarterOrDisable(int tokenCapacity, long refillIntervalMs, int taskPoolSize) {
        messageDispetcher = new MessageDispetcher(tokenCapacity, refillIntervalMs, taskPoolSize);
    }

    public void start() {
        log.info("Запуск приложения");
        try {
            DataExample.createTables();
            messageDispetcher.start();
            autoSaver.startAutoSave();
            log.info("Приложение успешно запущено");
        } catch (Exception e) {
            log.error("Ошибка при запуске приложения", e);
            throw new RuntimeException("Не удалось запустить приложение", e);
        }
    }

    public void stop() {
        log.info("Остановка приложения");
        try {
            // Сначала сохраняем данные
            farmService.flushCacheToDb();
            userService.flushCacheToDb();
            log.info("Кэш сохранён в базу данных");

            // Останавливаем сервисы
            autoSaver.stopAutoSave();
            messageDispetcher.stop();
            log.info("Сервисы остановлены");



            log.info("Соединение с базой данных закрыто");
        } catch (Exception e) {
            log.error("Ошибка при остановке приложения", e);
            throw new RuntimeException("Не удалось корректно остановить приложение", e);
        }
    }
}
