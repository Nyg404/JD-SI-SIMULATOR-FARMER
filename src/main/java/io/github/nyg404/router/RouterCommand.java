package io.github.nyg404.router;

import io.github.nyg404.commands.ICommands;
import org.telegram.telegrambots.meta.api.objects.Update;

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

    public void execute(Update update){
        for (ICommands cmd : commands){
            List<String> cmdNames = cmd.commands();
            String cmdPrefix = cmd.prefix();
            for (String nameCommands : cmdNames){
                String text = update.getMessage().getText().toLowerCase();
                if(update.hasMessage() && text.equals(cmdPrefix + nameCommands)){
                    cmd.execute(update);
                }
            }
        }
    }
}
