package ru.nedan.neverbuy.telegram.command;

import lombok.Getter;
import net.minecraft.client.MinecraftClient;
import ru.nedan.neverbuy.event.EventTelegramMessage;

@Getter
public abstract class TelegramCommand {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String usage;
    private final String desc;

    public TelegramCommand(String name, String usage, String dsc) {
        this.name = name;
        this.usage = usage;
        this.desc = dsc;
    }

    public abstract void execute(EventTelegramMessage e);
}
