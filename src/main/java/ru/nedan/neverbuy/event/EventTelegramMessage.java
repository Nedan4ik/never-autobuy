package ru.nedan.neverbuy.event;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.nedan.neverapi.event.api.Event;
import ru.nedan.neverbuy.telegram.TelegramAPI;

@Getter
@AllArgsConstructor
public class EventTelegramMessage extends Event {
    private JsonObject message;

    public void reply(String text) {
        JsonObject message = this.message.get("message").getAsJsonObject();
        TelegramAPI.reply(message, text, null);
    }

    public void reply(String text, JsonArray keyboard) {
        JsonObject message = this.message.get("message").getAsJsonObject();
        TelegramAPI.reply(message, text, keyboard);
    }
}
