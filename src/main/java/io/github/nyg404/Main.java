package io.github.nyg404;

import io.github.cdimascio.dotenv.Dotenv;
import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Slf4j
public class Main {
    private static final Dotenv dotenv = Dotenv.load();

    public static void main(String[] args) {
        String token = dotenv.get("TOKEN");
        if (token == null || token.isEmpty()) {
            log.error("Токен бота не найден в переменных окружения");
            throw new IllegalStateException("Токен бота не указан");
        }

        TelegramBotsLongPollingApplication application = new TelegramBotsLongPollingApplication();
        StarterOrDisable starterOrDisable = new StarterOrDisable(28, 1482, 2);

        try {
            starterOrDisable.start();
            startBot(application, token, new Bot(token, starterOrDisable.getUserService(), starterOrDisable.getFarmService()));
            log.info("Приложение успешно запущено");
        } catch (Exception e) {
            log.error("Ошибка при запуске приложения", e);
            starterOrDisable.stop();
            throw new RuntimeException("Не удалось запустить приложение", e);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Получен сигнал завершения, остановка приложения");
            starterOrDisable.stop();
        }));
    }

    private static void startBot(TelegramBotsLongPollingApplication app, String token, LongPollingUpdateConsumer consumer) {
        try {
            app.registerBot(token, consumer);
            log.info("Бот успешно зарегистрирован: {}", consumer.getClass().getName());
        } catch (TelegramApiException e) {
            log.error("Ошибка при регистрации бота", e);
            throw new RuntimeException("Не удалось зарегистрировать бота", e);
        }
    }
}
