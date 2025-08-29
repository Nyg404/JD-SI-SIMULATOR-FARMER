package io.github.nyg404.commands.test;

import io.github.nyg404.commands.ICommands;
import io.github.nyg404.db.model.FarmEntity;
import io.github.nyg404.db.model.UserEntity;
import io.github.nyg404.db.service.FarmService;
import io.github.nyg404.db.service.UserService;
import io.github.nyg404.farmenum.AnimalsType;
import lombok.extern.slf4j.Slf4j;
import org.telegram.telegrambots.meta.api.objects.Update;


import java.util.List;
import java.util.UUID;

@Slf4j
public class CreateUser implements ICommands {

    private final FarmService farmService;
    private final UserService userService;

    public CreateUser(FarmService farmService, UserService userService) {
        this.farmService = farmService;
        this.userService = userService;
    }

    @Override
    public List<String> commands() {
        return List.of("create");
    }

    @Override
    public String prefix() {
        return "/";
    }

    @Override
    public void execute(Update update) {
        long userId = update.getMessage().getFrom().getId();
        String chatId = update.getMessage().getChatId().toString();
        userService.test(userId);
        UserEntity user = userService.getUserById(userId);
        log.info("Айди {}, левел {}, опыт {}, требуемый {}", user.getId(), user.getLevel(), user.getCurrentXp(), user.getRequiredXp());

        FarmEntity farm = farmService.getFarmByOwnerAndChat(userId, chatId);

        if (farm == null) {
            farmService.createFarm(UUID.randomUUID(), chatId, user);
            farm = farmService.getFarmByOwnerAndChat(userId, chatId);

        }


        farm.getModules().getAnimals().add(AnimalsType.BEE, 123);

        log.info("Ферма пользователя: {}", farm.getId());

    }
}
