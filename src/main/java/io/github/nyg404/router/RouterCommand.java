package io.github.nyg404.router;

import io.github.nyg404.commands.ICommands;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Класс позволяющий регистрировать команды бота.
 * Автоматически подключает их.
 */
public class RouterCommand {
    private final List<ICommands> commands = new ArrayList<>();

    public void addCommands(ICommands... command){
        Collections.addAll(commands, command);
    }

    public void execute(Update update) throws TelegramApiException {
        if (!update.hasMessage() || update.getMessage().getText() == null) return;
        String text = update.getMessage().getText();

        for (ICommands cmd : commands){
            for (String name : cmd.commands()) {
                String prefix = cmd.prefix();
                if (text.toLowerCase().startsWith(prefix + name.toLowerCase())) {
                    cmd.execute(update);
                    return;
                }
            }
        }
    }

}
