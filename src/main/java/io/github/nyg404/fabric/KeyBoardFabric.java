package io.github.nyg404.fabric;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class KeyBoardFabric {

    private KeyBoardFabric() {  }


    public static InlineKeyboardMarkup markup(InlineKeyboardRow... rows) {
        List<InlineKeyboardRow> list = rows == null
                ? Collections.emptyList()
                : Arrays.stream(rows).filter(Objects::nonNull).collect(Collectors.toList());
        return new InlineKeyboardMarkup(list);
    }


    public static InlineKeyboardRow row(InlineKeyboardButton... buttons) {
        InlineKeyboardRow r = new InlineKeyboardRow();
        if (buttons != null) {
            r.addAll(Arrays.asList(buttons));
        }
        return r;
    }


    public static InlineKeyboardRow row(InlineKeyboardButton.InlineKeyboardButtonBuilder<?,?>... builders) {
        InlineKeyboardRow r = new InlineKeyboardRow();
        if (builders != null) {
            for (InlineKeyboardButton.InlineKeyboardButtonBuilder<?,?> b : builders) {
                if (b != null) {
                    r.add(b.build());
                }
            }
        }
        return r;
    }

    public static InlineKeyboardMarkup markupFromBuilderRows(InlineKeyboardButton.InlineKeyboardButtonBuilder<?,?>[]... rowsBuilders) {
        InlineKeyboardRow[] rows = Arrays.stream(rowsBuilders == null ? new InlineKeyboardButton.InlineKeyboardButtonBuilder[0][] : rowsBuilders)
                .map(KeyBoardFabric::row)
                .toArray(InlineKeyboardRow[]::new);
        return markup(rows);
    }
}
