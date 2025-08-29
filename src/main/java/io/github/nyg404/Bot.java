package io.github.nyg404;

import io.github.nyg404.commands.test.CreateUser;
import io.github.nyg404.commands.test.FarmCommand;
import io.github.nyg404.db.service.FarmService;
import io.github.nyg404.db.service.UserService;
import io.github.nyg404.router.RouterCommand;
import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

@Slf4j
public class Bot implements LongPollingSingleThreadUpdateConsumer {
    private final OkHttpTelegramClient client;
    private final RouterCommand routerCommand = new RouterCommand();

    public Bot(String token, UserService userService, FarmService farmService) {
        this.client = new OkHttpTelegramClient(token);
        routerCommand.addCommands(
                new CreateUser(farmService, userService),
                new FarmCommand(client, farmService, userService)
        );
        log.info("Бот инициализирован с токеном: {}", token);
    }

    @Override
    public void consume(Update update) {
        try {
            log.debug("Обработка обновления: {}", update.getUpdateId());
            routerCommand.execute(update);
        } catch (TelegramApiException e) {
            log.error("Ошибка при обработке обновления {}: {}", update.getUpdateId(), e.getMessage());
            throw new RuntimeException("Не удалось обработать обновление", e);
        }
    }
}
