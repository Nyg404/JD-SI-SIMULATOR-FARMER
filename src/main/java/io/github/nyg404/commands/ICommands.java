package io.github.nyg404.commands;

import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.List;

/**
 * Специальный интерфейс для создания команд.
 * <p>
 * Любая команда, обязана иметь хотя бы один указатель.
 * Префикс может быть не указан - по умолчанию будет {@code "/"}
 * </p>
 */
public interface ICommands {
    /**
     * Список команд, которая обрабатывает команда.
     * <p>
     *     Пример: {@code List.of("start" , "help")}
     * </p>
     * @return Возврат списка команд.
     */
    List<String> commands();

    /**
     * Префикс
     * @return Возвращает префикс, по которому команда обрабатывается.
     */
    String prefix();

    /**
     * Логика выполнение команды.
     * @param update
     */
    void execute(Update update) throws TelegramApiException;
}
