package ru.nedan.neverbuy;

import lombok.Getter;
import net.fabricmc.api.ModInitializer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import ru.nedan.neverapi.NeverAPI;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.TextBuilder;
import ru.nedan.neverapi.event.api.Event;
import ru.nedan.neverapi.event.impl.*;
import ru.nedan.neverapi.math.TimerUtility;
import ru.nedan.neverbuy.autobuy.AutoBuy;
import ru.nedan.neverbuy.config1.ConfigSystem;
import ru.nedan.neverbuy.connection.Client;
import ru.nedan.neverbuy.connection.Server;
import ru.nedan.neverbuy.connection.linkage.WebSocketClient;
import ru.nedan.neverbuy.connection.linkage.WebSocketServer;
import ru.nedan.neverbuy.event.EventLine;
import ru.nedan.neverbuy.interfaces.ab.ABWindow;
import ru.nedan.neverbuy.telegram.TelegramAPI;
import ru.nedan.neverbuy.telegram.command.TelegramCommandExecutor;
import ru.nedan.neverbuy.utils.CommandRegistrator;
import ru.nedan.neverbuy.utils.GenericContainerScreenHook;
import ru.nedan.neverbuy.utils.WaterMarkRenderer;

@Getter
public class NeverBuy implements ModInitializer {
    @Getter
    private static NeverBuy instance;

    @Getter
    private static String user = null;

    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private final AutoBuy autoBuy;

    static {
        System.loadLibrary("TestDLL");
    }

    public boolean state;

    @Override
    public void onInitialize() {
    }

//    private final Server server = new Server();
//    private final Client client = new Client();

    private final WebSocketClient client = new WebSocketClient("ws://localhost:8080/ws");
    private final WebSocketServer server = new WebSocketServer(8080);

    private final ABWindow abWindow = new ABWindow();

    private boolean afk;
    private final TimerUtility afkTimer = new TimerUtility();

    public String getCurrentAction() {
        if (state) return "Автобаит";
        else if (isAfk()) return "Афкашит";
        else if (mc.currentScreen instanceof TitleScreen || mc.currentScreen instanceof MultiplayerScreen)
            return "В меин меню";

        return "Играет";
    }

    public NeverBuy() {
        if (!NeverAPI.isInit()) new NeverAPI();

        instance = this;
        autoBuy = new AutoBuy();
        new TelegramCommandExecutor();

        TelegramAPI.start();
        Discord.rpc();

        Event.addListener(EventPlayerTick.class, e -> {
            if (mc.player.getVelocity().x != 0 || mc.player.getVelocity().z != 0)
                afkTimer.updateLast();

            afk = afkTimer.hasPasses(100000);

//            mc.options.keyForward.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), GLFW.GLFW_KEY_W));
//            mc.options.keyBack.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), GLFW.GLFW_KEY_S));
//            mc.options.keySprint.setPressed(InputUtil.isKeyPressed(mc.getWindow().getHandle(), GLFW.GLFW_KEY_LEFT_CONTROL));
        });

        Event.addListener(EventPress.class, e -> {
            if (e.getAction() == 1) {
                if (mc.currentScreen == null || mc.currentScreen instanceof GenericContainerScreen) {
                    if (e.getKey() == GLFW.GLFW_KEY_P) {
                        state = !state;

                        TextBuilder text;

                        if (state) {
                            text = new TextBuilder()
                                    .append("Автобай успешно ")
                                    .append("включен!", Formatting.GREEN);
                        } else {
                            text = new TextBuilder()
                                    .append("Автобай успешно ")
                                    .append("выключен!", Formatting.RED);
                        }

                        ChatUtility.sendMessage(text.build());
                    }
                }

                if (mc.currentScreen != null) return;

                if (e.getKey() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
                    mc.openScreen(abWindow);
                }
            }
        });

//        GlobalConfig.loadConfig("{\"settings\":{\"Задержка обновления\":{\"value\":1500}},\"items\":{\"Шлем крушителя\":{\"stackNbt\":\"{id:\\\"minecraft:netherite_helmet\\\",Count:1b,tag:{Damage:0,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"enchantments\":[{\"enchantmentKey\":\"enchantment.minecraft.aqua_affinity\",\"level\":1},{\"enchantmentKey\":\"enchantment.minecraft.respiration\",\"level\":3},{\"enchantmentKey\":\"enchantment.minecraft.unbreaking\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.projectile_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.blast_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.mending\",\"level\":1},{\"enchantmentKey\":\"enchantment.minecraft.fire_protection\",\"level\":5}]},\"Нагрудник крушителя\":{\"stackNbt\":\"{id:\\\"minecraft:netherite_chestplate\\\",Count:1b,tag:{Damage:0,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"enchantments\":[{\"enchantmentKey\":\"enchantment.minecraft.unbreaking\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.projectile_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.blast_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.mending\",\"level\":1},{\"enchantmentKey\":\"enchantment.minecraft.fire_protection\",\"level\":5}]},\"Поножи крушителя\":{\"stackNbt\":\"{id:\\\"minecraft:netherite_leggings\\\",Count:1b,tag:{Damage:0,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"enchantments\":[{\"enchantmentKey\":\"enchantment.minecraft.unbreaking\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.projectile_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.blast_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.mending\",\"level\":1},{\"enchantmentKey\":\"enchantment.minecraft.fire_protection\",\"level\":5}]},\"Ботинки крушителя\":{\"stackNbt\":\"{id:\\\"minecraft:netherite_boots\\\",Count:1b,tag:{Damage:0,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"enchantments\":[{\"enchantmentKey\":\"enchantment.minecraft.depth_strider\",\"level\":3},{\"enchantmentKey\":\"enchantment.minecraft.feather_falling\",\"level\":4},{\"enchantmentKey\":\"enchantment.minecraft.soul_speed\",\"level\":3},{\"enchantmentKey\":\"enchantment.minecraft.unbreaking\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.projectile_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.blast_protection\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.mending\",\"level\":1},{\"enchantmentKey\":\"enchantment.minecraft.fire_protection\",\"level\":5}]},\"Меч Крушителя\":{\"stackNbt\":\"{id:\\\"minecraft:netherite_sword\\\",Count:1b,tag:{Damage:0,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"tooltip\":[\"Вампиризм II\",\"Детекция III\",\"Опытный III\",\"Яд III\",\"Окисление II\"],\"enchantments\":[{\"enchantmentKey\":\"enchantment.minecraft.bane_of_arthropods\",\"level\":7},{\"enchantmentKey\":\"enchantment.minecraft.sharpness\",\"level\":7},{\"enchantmentKey\":\"enchantment.minecraft.smite\",\"level\":7},{\"enchantmentKey\":\"enchantment.minecraft.fire_aspect\",\"level\":2},{\"enchantmentKey\":\"enchantment.minecraft.looting\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.mending\",\"level\":1},{\"enchantmentKey\":\"enchantment.minecraft.sweeping\",\"level\":3},{\"enchantmentKey\":\"enchantment.minecraft.unbreaking\",\"level\":5}]},\"Кирка Крушителя\":{\"stackNbt\":\"{id:\\\"minecraft:netherite_pickaxe\\\",Count:1b,tag:{Damage:0,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"tooltip\":[\"Магнит\",\"Пингер\",\"Паутина\",\"Бульдозер II\",\"Авто-Плавка\",\"Опытный III\"],\"enchantments\":[{\"enchantmentKey\":\"enchantment.minecraft.efficiency\",\"level\":10},{\"enchantmentKey\":\"enchantment.minecraft.fortune\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.mending\",\"level\":1},{\"enchantmentKey\":\"enchantment.minecraft.unbreaking\",\"level\":5}]},\"Чарка\":{\"stackNbt\":\"{id:\\\"minecraft:enchanted_golden_apple\\\",Count:1b}\"},\"Отмычка к сферам\":{\"stackNbt\":\"{id:\\\"minecraft:tripwire_hook\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"tooltip\":[\"Этой отмычкой можно\",\"Открыть хранилище\",\"С Сферами\"]},\"Трапка\":{\"stackNbt\":\"{id:\\\"minecraft:netherite_scrap\\\",Count:1b}\",\"tag\":\"trap\"},\"Божья Аура\":{\"stackNbt\":\"{id:\\\"minecraft:phantom_membrane\\\",Count:1b}\",\"tag\":\"godsaura\"},\"Элитры\":{\"stackNbt\":\"{id:\\\"minecraft:elytra\\\",Count:1b,tag:{Damage:0,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"enchantments\":[{\"enchantmentKey\":\"enchantment.minecraft.unbreaking\",\"level\":5},{\"enchantmentKey\":\"enchantment.minecraft.mending\",\"level\":1}]},\"Таер Вайт\":{\"stackNbt\":\"{id:\\\"minecraft:tnt\\\",Count:1b}\",\"tag\":\"tier1\"},\"Таер Блэк\":{\"stackNbt\":\"{id:\\\"minecraft:tnt\\\",Count:1b}\",\"tag\":\"tier2\"},\"Зелье Отрыжки\":{\"stackNbt\":\"{id:\\\"minecraft:splash_potion\\\",Count:1b,tag:{CustomPotionColor:16737792,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"effects\":[{\"effectKey\":\"effect.minecraft.blindness\",\"duration\":200,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.glowing\",\"duration\":3600,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.hunger\",\"duration\":1800,\"amplifier\":10},{\"effectKey\":\"effect.minecraft.slowness\",\"duration\":3600,\"amplifier\":2},{\"effectKey\":\"effect.minecraft.wither\",\"duration\":600,\"amplifier\":4}]},\"Зелье Победителя\":{\"stackNbt\":\"{id:\\\"minecraft:splash_potion\\\",Count:1b,tag:{CustomPotionColor:65280,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"effects\":[{\"effectKey\":\"effect.minecraft.health_boost\",\"duration\":3600,\"amplifier\":1},{\"effectKey\":\"effect.minecraft.resistance\",\"duration\":1200,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.invisibility\",\"duration\":18000,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.regeneration\",\"duration\":1200,\"amplifier\":1}]},\"Зелье Медика\":{\"stackNbt\":\"{id:\\\"minecraft:splash_potion\\\",Count:1b,tag:{CustomPotionColor:16711935,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"effects\":[{\"effectKey\":\"effect.minecraft.health_boost\",\"duration\":900,\"amplifier\":2},{\"effectKey\":\"effect.minecraft.regeneration\",\"duration\":900,\"amplifier\":2}]},\"Серная Кислота\":{\"stackNbt\":\"{id:\\\"minecraft:splash_potion\\\",Count:1b,tag:{CustomPotionColor:10092339,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"effects\":[{\"effectKey\":\"effect.minecraft.poison\",\"duration\":1000,\"amplifier\":1},{\"effectKey\":\"effect.minecraft.slowness\",\"duration\":1800,\"amplifier\":3},{\"effectKey\":\"effect.minecraft.weakness\",\"duration\":1800,\"amplifier\":2},{\"effectKey\":\"effect.minecraft.wither\",\"duration\":600,\"amplifier\":4}]},\"Зелье Агента\":{\"stackNbt\":\"{id:\\\"minecraft:splash_potion\\\",Count:1b,tag:{CustomPotionColor:16776960,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"effects\":[{\"effectKey\":\"effect.minecraft.invisibility\",\"duration\":18000,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.fire_resistance\",\"duration\":18000,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.speed\",\"duration\":18000,\"amplifier\":2},{\"effectKey\":\"effect.minecraft.haste\",\"duration\":3600,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.strength\",\"duration\":6000,\"amplifier\":2}]},\"Зелье Киллера\":{\"stackNbt\":\"{id:\\\"minecraft:splash_potion\\\",Count:1b,tag:{CustomPotionColor:13369344,Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"effects\":[{\"effectKey\":\"effect.minecraft.resistance\",\"duration\":3600,\"amplifier\":0},{\"effectKey\":\"effect.minecraft.strength\",\"duration\":1800,\"amplifier\":3}]},\"Сфера Андромеды\":{\"stackNbt\":\"{id:\\\"minecraft:player_head\\\",Count:1b,tag:{SkullOwner:{Properties:{textures:[{Value:\\\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDRmZmUzZjM1OGYyMDliYWQ4ZmZmNGRjNDgyNDVkOWJhZjBhMDMxYjNjMWVlNmI3NTg0NjBhMzM5YjE1MTllMiJ9fX0\\\"}]},Id:[I;-409043918,-1171898787,-1747900738,1613574445]}}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":3.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.movement_speed\",\"value\":0.15,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":-4.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":2.0,\"operation\":\"ADDITION\"}]},\"Сфера Титана\":{\"stackNbt\":\"{id:\\\"minecraft:player_head\\\",Count:1b,tag:{SkullOwner:{Properties:{textures:[{Value:\\\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTAzN2JiYmViNjJlMTAyMGRmOWEwNmM0ZWRkNjAzMzBlNzA2MzBkMDkwZjA5NGQ4Nzc2YzJiZDEzNWRlYzIyIn19fQ\\\"}]},Id:[I;948851494,1905995944,-1587568059,-1930302791]}}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.armor_toughness\",\"value\":3.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.movement_speed\",\"value\":-0.15,\"operation\":\"MULTIPLY_BASE\"}]},\"Сфера Аполлона\":{\"stackNbt\":\"{id:\\\"minecraft:player_head\\\",Count:1b,tag:{SkullOwner:{Properties:{textures:[{Value:\\\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjQxMTdiNjAxOGZlZjBkNTE1NjcyMTczZTNiMjZlNjYwZDY1MWU1ODc2YmE2ZDAzZTUzNDIyNzBjNDliZWM4MCJ9fX0\\\"}]},Id:[I;-583276185,1226649644,-1204324405,-1669610114]}}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.movement_speed\",\"value\":-0.1,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":4.0,\"operation\":\"ADDITION\"}]},\"Сфера Астрея\":{\"stackNbt\":\"{id:\\\"minecraft:player_head\\\",Count:1b,tag:{SkullOwner:{Properties:{textures:[{Value:\\\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWE1YWFkZDUyYTVmYWI5NzA4ODE0NTFhZGY1NmZiYjQ5M2EzNTg1NmVhOTZmNTRlMzJlZWE2NjJkNzg3ZWQyMCJ9fX0\\\"}]},Id:[I;1973113463,39597456,-1350933335,352009817]}}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.attack_speed\",\"value\":-0.15,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":3.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":4.0,\"operation\":\"ADDITION\"}]},\"Сфера Осириса\":{\"stackNbt\":\"{id:\\\"minecraft:player_head\\\",Count:1b,tag:{SkullOwner:{Properties:{textures:[{Value:\\\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDgxMzYzNWJkODZiMTcxYmJlMTQzYWQ3MWUwOTAyMjkyNjQ5Y2IzYWI4NDQwZWQwMGY4NWNhNmNhMzgyOTkzNiJ9fX0\\\"}]},Id:[I;-344931716,-1185402122,-1547537939,-733767741]}}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.attack_knockback\",\"value\":0.15,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.knockback_resistance\",\"value\":-0.15,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":2.0,\"operation\":\"ADDITION\"}]},\"Сфера Пандоры\":{\"stackNbt\":\"{id:\\\"minecraft:player_head\\\",Count:1b,tag:{SkullOwner:{Properties:{textures:[{Value:\\\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGU1MWU2NWViNDA1Mjc3MjM4MmM5ZTUwN2E1NGJkZWQ0M2UzOWY3NTViNWRkZjU1YjNmMzk0NDNjZWQ0NjdmNCJ9fX0\\\"}]},Id:[I;-1353476096,948187814,-1596066254,111158627]}}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.movement_speed\",\"value\":0.1,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":0.25,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":-0.1,\"operation\":\"MULTIPLY_BASE\"}]},\"Сфера Химеры\":{\"stackNbt\":\"{id:\\\"minecraft:player_head\\\",Count:1b,tag:{SkullOwner:{Properties:{textures:[{Value:\\\"e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWZhYmVlZDQyNGIyNTJhODk0NWE2NDQyYjQ2MmQ1ZjMxNDcwMWE4MTZkYTJkMGE2OWNjZGZjZmQ3NDZlNTg4ZSJ9fX0\\\"}]},Id:[I;-259687615,1038236524,-1643836608,-598286448]}}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":-2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":3.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.attack_speed\",\"value\":0.15,\"operation\":\"MULTIPLY_BASE\"}]},\"Талисман Крушителя\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":3.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.armor_toughness\",\"value\":2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":4.0,\"operation\":\"ADDITION\"}]},\"Талисман Карателя\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.movement_speed\",\"value\":0.1,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":-4.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":7.0,\"operation\":\"ADDITION\"}]},\"Талисман Гармонии\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":2.0,\"operation\":\"ADDITION\"}]},\"Талисман Грани\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.movement_speed\",\"value\":0.15,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":-4.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":3.0,\"operation\":\"ADDITION\"}]},\"Талисман Дедала\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":-4.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":5.0,\"operation\":\"ADDITION\"}]},\"Талисман Тритона\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.armor_toughness\",\"value\":-2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":2.0,\"operation\":\"ADDITION\"}]},\"Талисман Феникса\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.attack_speed\",\"value\":0.1,\"operation\":\"MULTIPLY_BASE\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":6.0,\"operation\":\"ADDITION\"}]},\"Талисман Ехидны\":{\"stackNbt\":\"{id:\\\"minecraft:totem_of_undying\\\",Count:1b,tag:{Enchantments:[{lvl:1s,id:\\\"minecraft:unbreaking\\\"}]}}\",\"attributes\":[{\"attributeKey\":\"attribute.name.generic.armor\",\"value\":-2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.armor_toughness\",\"value\":-2.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.max_health\",\"value\":-4.0,\"operation\":\"ADDITION\"},{\"attributeKey\":\"attribute.name.generic.attack_damage\",\"value\":6.0,\"operation\":\"ADDITION\"}]}}}");

        ConfigSystem.readConfigs();
        Runtime.getRuntime().addShutdownHook(new Thread(ConfigSystem::saveConfigs));

        EventMessage.addListener(EventLine.class, e -> {
        });

        Event.addListener(EventWindowOpen.class, e -> {
            if (server.isServerOpened())
                server.send("WINDOWOPENED|" + (e.getScreen() == null ? null : e.getScreen().getClass().getSimpleName()));

            if (e.getScreen() instanceof GenericContainerScreen) {
                e.setScreen(new GenericContainerScreenHook((GenericContainerScreen) e.getScreen()));
            }
        });

        CommandRegistrator.registerCommands();

        Event.addListener(EventRender2D.class, e -> WaterMarkRenderer.render());
    }

    public void onInitUser(String username) {
        user = username;
    }
}
