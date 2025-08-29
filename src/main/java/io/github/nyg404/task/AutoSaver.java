package io.github.nyg404.task;

import io.github.nyg404.db.service.FarmService;
import io.github.nyg404.db.service.UserService;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
public class AutoSaver {
    private final FarmService farmService;
    private final UserService userService;
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public AutoSaver(FarmService farmService, UserService userService) {
        this.farmService = farmService;
        this.userService = userService;
    }

    public void startAutoSave() {
        log.info("Запуск автосохранения с интервалом 60 секунд");
        scheduler.scheduleAtFixedRate(() -> {
            try {
                saveWithRetry(() -> {
                    farmService.flushCacheToDb();
                    userService.flushCacheToDb();
                    log.info("Данные успешно сохранены в базу!");
                }, 3);
            } catch (Exception e) {
                log.error("Не удалось выполнить автосохранение после всех попыток", e);
            }
        }, 1, 60, TimeUnit.SECONDS); // Увеличен интервал до 60 секунд
    }

    public void stopAutoSave() {
        log.info("Остановка автосохранения");
        try {
            if (!scheduler.awaitTermination(15, TimeUnit.SECONDS)) {
                log.warn("Scheduler не завершился в течение 15 секунд, принудительная остановка");
                saveWithRetry(() -> {
                    farmService.flushCacheToDb();
                    userService.flushCacheToDb();
                    log.info("Финальное сохранение данных выполнено");
                }, 3);
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            log.error("Ошибка при остановке автосохранения", e);
            Thread.currentThread().interrupt(); // Восстановить флаг прерывания
        }
    }

    private void saveWithRetry(Runnable saveAction, int maxRetries) {
        int attempt = 1;
        while (attempt <= maxRetries) {
            try {
                saveAction.run();
                return;
            } catch (Exception e) {
                log.warn("Попытка {} автосохранения не удалась: {}", attempt, e.getMessage());
                if (attempt == maxRetries) {
                    throw new RuntimeException("Не удалось сохранить данные после " + maxRetries + " попыток", e);
                }
                attempt++;
                try {
                    Thread.sleep(1000); // Задержка перед повторной попыткой
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Прервано во время ожидания повторной попытки", ie);
                }
            }
        }
    }
}
