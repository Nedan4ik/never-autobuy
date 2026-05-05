package ru.nedan.neverbuy.telegram.command;

import com.google.common.eventbus.Subscribe;
import net.minecraft.client.util.ScreenshotUtils;
import org.lwjgl.glfw.GLFW;
import ru.nedan.neverapi.NeverAPI;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.KeyUtil;
import ru.nedan.neverapi.event.api.Event;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.event.EventTelegramMessage;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public class TelegramCommandExecutor {
    public static boolean ACTIVE_SCREENSHOT_COMMAND = false;
    private final List<TelegramCommand> commands = new ArrayList<>();

    public TelegramCommandExecutor() {
        commands.add(new TelegramCommand("Баланс", "баланс", "Отправляет ваш баланс в чат телеграм") {
            @Override
            public void execute(EventTelegramMessage e) {
                NumberFormat format = NumberFormat.getInstance(Locale.US);

                e.reply("Ваш баланс: " + format.format(NeverBuy.getInstance().getAutoBuy().balance).replaceAll(",", "."));
            }
        });

        commands.add(new TelegramCommand("Скрин", "скрин", "Скринит игру и отправляет его в чат телеграм") {
            @Override
            public void execute(EventTelegramMessage e) {
                ACTIVE_SCREENSHOT_COMMAND = true;
                ScreenshotUtils.saveScreenshot(mc.runDirectory, mc.getWindow().getFramebufferWidth(), mc.getWindow().getFramebufferHeight(), mc.getFramebuffer(), (p_lambda$onKeyEvent$3_1_) -> ChatUtility.sendMessage("Успешно заскринил!"));
            }
        });

        commands.add(new TelegramCommand("Эмулировать", "эмулировать [время] [клавиша]", "Эмулирует нажатие кнопки в игре") {
            @Override
            public void execute(EventTelegramMessage e) {
                String[] args = e.getMessage().getAsJsonObject("message").get("text").getAsString().split(" ");

                if (args.length < 3) {
                    e.reply("Недостаточно аргументов. Использование: " + getUsage());
                    return;
                }

                long millis;

                try {
                    millis = Long.parseLong(args[1]);
                } catch (NumberFormatException ex) {
                    e.reply(args[1] + " не является числом!");
                    return;
                }

                args = Arrays.copyOfRange(args, 2, args.length);

                List<Integer> keyCodes = new ArrayList<>();

                for (String key : args) {
                    int keyCode = KeyUtil.getKey(key.toUpperCase());
                    if (keyCode != -1) {
                        keyCodes.add(keyCode);
                    } else {
                        e.reply("Неизвестная клавиша: " + key);
                    }
                }

                try {
                    CompletableFuture.runAsync(() -> {
                        for (int keyCode : keyCodes) {
                            e.reply("Нажал " + KeyUtil.getKey(keyCode));
                            mc.execute(() -> mc.keyboard.onKey(mc.getWindow().getHandle(), keyCode, GLFW.glfwGetKeyScancode(keyCode), 1, 0));
                        }

                        try {
                            Thread.sleep(millis);
                        } catch (InterruptedException ex) {
                        }

                        for (int keyCode : keyCodes) {
                            e.reply("Отжал " + KeyUtil.getKey(keyCode));
                            mc.execute(() -> mc.keyboard.onKey(mc.getWindow().getHandle(), keyCode, GLFW.glfwGetKeyScancode(keyCode), 0, 0));
                        }
                    });

                } catch (IllegalArgumentException ex) {
                    e.reply("Ошибка при обработке клавиш: " + e.getMessage());
                }
            }
        });

        commands.add(new TelegramCommand("Помощь", "помощь", "Отправляет этот список команд") {
            @Override
            public void execute(EventTelegramMessage e) {
                StringBuilder message = new StringBuilder("Список всех команд\n");
                message.append("Название: использование - описание\n");

                for (TelegramCommand command : commands) {
                    message.append(commands.indexOf(command) + 1).append(". ").append(command.getName()).append(": ").append(command.getUsage()).append(" - ").append(command.getDesc()).append("\n");
                }

                e.reply(message.toString());
            }
        });

        commands.add(new TelegramCommand("Чат", "чат [сообщение]", "Отправляет сообщение в чат майнкрафта") {
            @Override
            public void execute(EventTelegramMessage e) {
                String message = e.getMessage().getAsJsonObject("message").get("text").getAsString();
                mc.player.sendChatMessage(message.substring(4));
            }
        });

        Event.addListener(EventTelegramMessage.class, event -> {
            String text = event.getMessage().getAsJsonObject("message").get("text").getAsString();
            String commandName = text.split(" ")[0];
            for (TelegramCommand command : commands) {
                if (command.getName().equalsIgnoreCase(commandName)) {
                    command.execute(event);
                    break;
                }
            }
        });
    }
}
