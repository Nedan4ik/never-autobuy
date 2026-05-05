package ru.nedan.neverbuy;

import net.fabricmc.loader.api.FabricLoader;
import ru.nedan.neverapi.etc.discord.DiscordEventHandlers;
import ru.nedan.neverapi.etc.discord.DiscordRPC;
import ru.nedan.neverapi.etc.discord.DiscordRichPresence;

public class Discord {
    private static boolean running;

    public static String customDiscordState = "";

    public static void rpc() {
        running = true;

        DiscordEventHandlers eventHandlers = new DiscordEventHandlers.Builder()
                .ready((user) -> NeverBuy.getInstance().onInitUser(user.username))
                .build();

        DiscordRichPresence.Builder discordRichPresence = new DiscordRichPresence.Builder()
                .setStartTimestamp((System.currentTimeMillis()))
                .setLargeImage("https://i.imgur.com/XPnDYev.gif")
                .setState("Версия: " + getModVersion());

        DiscordRPC.INSTANCE.Discord_Initialize("1377293254663471205", eventHandlers, true, "1212");

        new Thread(() -> {
            try {
                while (isRunning()) {
                    DiscordRPC.INSTANCE.Discord_RunCallbacks();

                    discordRichPresence
                            .setDetails(customDiscordState.isEmpty() ? NeverBuy.getInstance().getCurrentAction() : customDiscordState);

                    DiscordRPC.INSTANCE.Discord_UpdatePresence(discordRichPresence.build());
                    Thread.sleep(15 * 1000);
                }
            } catch (Exception e) {
                e.printStackTrace(System.err);
            }
        }).start();
    }

    public static void stop() {
        DiscordRPC.INSTANCE.Discord_Shutdown();
        running = false;
    }

    private static boolean isRunning() {
        return running;
    }

    public static String getModVersion() {
        return FabricLoader.getInstance()
                .getModContainer("neverbuy")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
    }
}
