package io.github.nyg404;

import io.github.nyg404.router.RouterCommand;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.Update;

public class Bot implements LongPollingSingleThreadUpdateConsumer {
    private final OkHttpTelegramClient client;
    // Роутер команд
    private final RouterCommand routerCommand = new RouterCommand();

    public Bot(String token) {
        this.client = new OkHttpTelegramClient(token);

        // Регестрация команд в боте
        routerCommand.addCommands();
    }

    @Override
    public void consume(Update update) {
        // Метод, для выполнение команд.
        routerCommand.execute(update);
    }
}
