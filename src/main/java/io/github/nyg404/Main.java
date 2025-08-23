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
        TelegramBotsLongPollingApplication application = new TelegramBotsLongPollingApplication();


        startBot(application, token, new Bot(token));
    }

    private static void startBot(TelegramBotsLongPollingApplication app, String token, LongPollingUpdateConsumer consumer) {
        try {
            app.registerBot(token, consumer);
            log.info("Бот успешно запущен {}", consumer.getClass().getName());
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }
}