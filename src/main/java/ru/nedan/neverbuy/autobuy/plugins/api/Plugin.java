package ru.nedan.neverbuy.autobuy.plugins.api;

import net.minecraft.client.MinecraftClient;
import ru.nedan.neverapi.event.impl.EventMessage;

public class Plugin {

    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public void onMessage(EventMessage eventMessage, AutoBuyProcess process) {

    }

    public void onTick(AutoBuyProcess process) {

    }

}
