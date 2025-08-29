package io.github.nyg404.commands.test;

import io.github.nyg404.commands.ICommands;
import io.github.nyg404.db.model.FarmEntity;
import io.github.nyg404.db.model.UserEntity;
import io.github.nyg404.db.service.FarmService;
import io.github.nyg404.db.service.UserService;
import io.github.nyg404.farmenum.AnimalsType;
import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class FarmCommand implements ICommands {
    private final OkHttpTelegramClient client;
    private final FarmService farmService;
    private final UserService userService;

    public FarmCommand(OkHttpTelegramClient client, FarmService farmService, UserService userService) {
        this.client = client;
        this.farmService = farmService;
        this.userService = userService;
    }

    @Override
    public List<String> commands() {
        return List.of("farm");
    }

    @Override
    public String prefix() {
        return "/";
    }

    @Override
    public void execute(Update update) throws TelegramApiException {
        String chatId = update.getMessage().getChatId().toString();
        long userId = update.getMessage().getFrom().getId();
        String text = update.getMessage().getText().trim();

        UserEntity user = userService.getUserById(userId);
        if (user == null) {
            sendMessage(chatId, "🚫 Пользователь не найден. Попробуйте зарегистрироваться с помощью /start");
            log.info("Пользователь не найден: userId={}", userId);
            return;
        }

        FarmEntity farm = farmService.getFarmByOwnerAndChat(userId, chatId);
        if (farm == null) {
            sendMessage(chatId, "🚜 У вас нет фермы. Создайте её с помощью /createfarm");
            log.info("Ферма не найдена для userId={}", userId);
            return;
        }

        // Если команда /farm без аргументов
        if (text.equals("/farm")) {
            sendFarmInfo(chatId, farm);
            return;
        }

        String[] parts = text.split("\\s+"); // /farm add BEE 10
        if (parts.length != 4) {
            sendMessage(chatId, """
                ❗ Неверный формат команды. Используйте:
                /farm [add|set|remove] [тип] [количество]
                Пример: /farm add BEE 10
                Доступные типы: %s
                Для просмотра состояния фермы: /farm
                """.formatted(String.join(", ", Arrays.stream(AnimalsType.values()).map(Enum::name).toList())));
            log.info("Неверный формат команды: text={}, userId={}", text, userId);
            return;
        }

        String action = parts[1].toLowerCase();
        String typeStr = parts[2].toUpperCase();
        int count;
        try {
            count = Integer.parseInt(parts[3]);
            if (count < 0) {
                sendMessage(chatId, "❌ Количество не может быть отрицательным");
                log.info("Отрицательное количество: count={}, userId={}", count, userId);
                return;
            }
        } catch (NumberFormatException e) {
            sendMessage(chatId, "❌ Неверное количество: " + parts[3]);
            log.info("Неверное количество: count={}, userId={}", parts[3], userId);
            return;
        }

        AnimalsType type;
        try {
            type = AnimalsType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            sendMessage(chatId, """
                ❌ Неверный тип животного: %s
                Доступные типы: %s
                """.formatted(typeStr, String.join(", ", Arrays.stream(AnimalsType.values()).map(Enum::name).toList())));
            log.info("Неверный тип животного: type={}, userId={}", typeStr, userId);
            return;
        }

        switch (action) {
            case "add" -> {
                farmService.addAnimal(farm, type, count);
                sendMessage(chatId, "✅ Добавлено %d %s на ферму!%n%s".formatted(count, type, getFarmSummary(farm)));
                log.info("Добавлено {} {} на ферму userId={}", count, type, userId);
            }
            case "set" -> {
                farmService.setAnimal(farm, type, count);
                sendMessage(chatId, "✅ Установлено %d %s на ферме!%n%s".formatted(count, type, getFarmSummary(farm)));
                log.info("Установлено {} {} на ферме userId={}", count, type, userId);
            }
            case "remove" -> {
                farmService.removeAnimal(farm, type, count);
                sendMessage(chatId, "✅ Удалено %d %s с фермы!%n%s".formatted(count, type, getFarmSummary(farm)));
                log.info("Удалено {} {} с фермы userId={}", count, type, userId);
            }
            default -> {
                sendMessage(chatId, "❌ Неизвестное действие: %s. Доступные действия: add, set, remove".formatted(action));
                log.info("Неизвестное действие: action={}, userId={}", action, userId);
            }
        }
    }

    private void sendFarmInfo(String chatId, FarmEntity farm) throws TelegramApiException {
        sendMessage(chatId, """
            🚜 Ваша ферма:
            %s
            Используйте /farm [add|set|remove] [тип] [количество] для управления животными.
            Пример: /farm add BEE 10
            """.formatted(getFarmSummary(farm)));
        log.info("Отправлено состояние фермы для chatId={}", chatId);
    }

    private String getFarmSummary(FarmEntity farm) {
        var animals = farm.getModules().getAnimals();
        return """
            🐷 Свиньи: %d
            🐝 Пчёлы: %d
            """.formatted(animals.getCount(AnimalsType.PIG), animals.getCount(AnimalsType.BEE));
    }

    private void sendMessage(String chatId, String message) throws TelegramApiException {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId)
                .text(message)
                .build();

        client.execute(sendMessage);
    }
}