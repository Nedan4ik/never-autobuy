package ru.nedan.neverbuy.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import org.apache.commons.lang3.RandomStringUtils;
import ru.nedan.neverapi.NeverAPI;
import ru.nedan.neverapi.command.Argument;
import ru.nedan.neverapi.command.Command;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.TextBuilder;
import ru.nedan.neverapi.http.HttpUtil;
import ru.nedan.neverbuy.Discord;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.autobuy.PriceMap;
import ru.nedan.neverbuy.config1.ConfigSystem;
import ru.nedan.neverbuy.config1.GlobalConfig;
import ru.nedan.neverbuy.config1.configs.PricesConfig;
import ru.nedan.neverbuy.connection.Client;
import ru.nedan.neverbuy.connection.Server;
import ru.nedan.neverbuy.interfaces.ab.render.impl.LeftBoardRenderer;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class CommandRegistrator {

    public static void registerCommands() {
//        Server server = NeverBuy.getInstance().getServer();
//        Client client = NeverBuy.getInstance().getClient();

        NeverAPI.getApi().getCommandManager().registerCommand(
                new Command("loadConfig", ".loadConfig [type]",
                        new Argument("system", s -> s.equalsIgnoreCase(".loadConfig ")),
                        new Argument("default", s -> s.equalsIgnoreCase(".loadConfig "))) {

                    @Override
                    public void execute(String... strings) {
                        JsonObject object = new JsonObject();
                        object.addProperty("username", NeverBuy.getUser());
                        String type = strings[1];

                        HttpUtil.Request requestBuilder = new HttpUtil.RequestBuilder()
                                .setMethod("POST")
                                .setBody(object.toString())
                                .setConsumer((c) -> {
                                    c.setDoOutput(true);
                                })
                                .setUrl(type.equalsIgnoreCase("system") ? "http://5.83.140.207:25776/config" : "http://5.83.140.207:25776/defaultConfig")
                                .build();

                        try {
                            String string = requestBuilder.execute();

                            LeftBoardRenderer leftBoard = LeftBoardRenderer.getInstance();

                            if (leftBoard != null) {
                                leftBoard.setActiveItem(null);
                            }

                            PriceMap priceMap = NeverBuy.getInstance().getAutoBuy().getPriceMap();
                            priceMap.allPrices().clear();

                            GlobalConfig.loadConfig(string);
                        } catch (Exception e) {
                            ChatUtility.sendMessage(
                                    new TextBuilder()
                                            .append("Произошла неизвестная ошибка: ")
                                            .append(e.getMessage(), Formatting.RED)
                                            .build()
                            );

                            e.printStackTrace();
                        }

                    }
                }
        );

        NeverAPI.getApi().getCommandManager().registerCommand(
                new Command("config", ".config [save/load/dir] [file/url]",
                        new Argument("save", s -> s.equalsIgnoreCase(".config ")),
                        new Argument("load", s -> s.equalsIgnoreCase(".config ")),
                        new Argument("dir", s -> s.equalsIgnoreCase(".config ")),
                        new Argument("url", s -> s.equalsIgnoreCase(".config load "))) {
                    @Override
                    public void execute(String... strings) {
                        PricesConfig config = ConfigSystem.getConfig(PricesConfig.class);

                        String action = strings[1];

                        if (action.equalsIgnoreCase("dir")) {
                            File configDir = new File("./config").getAbsoluteFile();
                            if (!configDir.exists()) configDir.mkdirs();

                            String os = Util.getOperatingSystem().name().toLowerCase();

                            try {
                                ProcessBuilder builder;

                                if (os.contains("windows")) {
                                    builder = new ProcessBuilder("explorer.exe", configDir.getAbsolutePath());
                                } else if (os.contains("mac")) {
                                    builder = new ProcessBuilder("open", configDir.getAbsolutePath());
                                } else if (os.contains("linux")) {
                                    builder = new ProcessBuilder("xdg-open", configDir.getAbsolutePath());
                                } else {
                                    System.out.println("Unsupported OS: " + os);
                                    return;
                                }

                                builder.start();
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                            return;
                        }

                        String prop = strings[2];

                        switch (action.toLowerCase()) {
                            case "save": {
                                config.saveInConfig(prop);
                                ChatUtility.sendMessage(
                                        new TextBuilder()
                                                .append("Конфиг ")
                                                .append("успешно", Formatting.GREEN)
                                                .append(" сохранён под названием: \"")
                                                .append(prop, Formatting.GOLD)
                                                .append("\"")
                                                .build()
                                );

                                break;
                            }
                            case "load": {
                                File file = new File("./config/" + prop + ".prices");

                                if (file.exists()) {
                                    config.readFromFile(prop);
                                    return;
                                }

                                HttpUtil.Request builder = new HttpUtil.RequestBuilder()
                                        .setMethod("GET")
                                        .setUrl(prop)
                                        .build();

                                try {
                                    String string = builder.execute();

                                    JsonElement element = new JsonParser().parse(string);
                                    JsonObject object = element.getAsJsonObject();
                                    config.read(object);
                                } catch (JsonSyntaxException e) {
                                    ChatUtility.sendMessage(
                                            new TextBuilder()
                                                    .append("Ошибка парсинга JSON: ")
                                                    .append(e.getMessage(), Formatting.RED)
                                                    .build()
                                    );
                                } catch (Exception e) {
                                    ChatUtility.sendMessage(
                                            new TextBuilder()
                                                    .append("Произошла неизвестная ошибка: ")
                                                    .append(e.getMessage(), Formatting.RED)
                                                    .build()
                                    );
                                }

                                break;
                            }
                            default:
                                ChatUtility.sendMessage(this.getUsage());
                                break;
                        }
                    }

                    @Override
                    public List<Argument> getDynamicArguments() {
                        List<Argument> arguments = new ArrayList<>();

                        File configDir = new File("./config/");

                        if (configDir.exists() && configDir.isDirectory()) {
                            File[] files = configDir.listFiles((dir, name) -> name.endsWith(".prices"));
                            if (files != null) {
                                for (File file : files) {
                                    arguments.add(new Argument(file.getName().replace(".prices", ""), (s) -> s.equalsIgnoreCase(".config load ")));
                                }
                            }
                        }

                        return arguments;
                    }
                }
        );

        NeverAPI.getApi().getCommandManager().registerCommand(new Command("server", ".server [connect/open/disconnect/close/test]",
                new Argument("connect", string -> string.equalsIgnoreCase(".server ")),
                new Argument("open", string -> string.equalsIgnoreCase(".server ")),
                new Argument("disconnect", string -> string.equalsIgnoreCase(".server ")),
                new Argument("close", string -> string.equalsIgnoreCase(".server ")),
                new Argument("test", string -> string.equalsIgnoreCase(".server "))) {
            @Override
            public void execute(String[] args) {
                if (args.length > 1) {
                    String action = args[1];

                    switch (action.toLowerCase()) {
                        case "connect": {
                            if (NeverBuy.getInstance().getServer().isServerOpened()) {
                                MutableText mutableText = new LiteralText("")
                                        .append(new LiteralText("Ошибка!").formatted(Formatting.RED))
                                        .append(" Вы подключаетесь к серверу с той же сессии, на которой он был запущен. ")
                                        .append(new LiteralText("Запустите новую сессию игры").formatted(Formatting.YELLOW))
                                        .append(" и напишите ")
                                        .append(new LiteralText(".server connect").formatted(Formatting.GOLD))
                                        .append(" для подключения!");

                                ChatUtility.sendMessage(mutableText);
                                break;
                            }

                            CompletableFuture.runAsync(() -> {
                                try {
                                    NeverBuy.getInstance().getClient().connect();
                                } catch (Exception e) {
                                    ChatUtility.sendMessage(new LiteralText("Ошибка! Сервер не запущен! Напишите ")
                                            .append(new LiteralText(".server open").formatted(Formatting.GOLD))
                                            .append(" чтобы открыть сервер!").formatted(Formatting.RED));
                                }
                            });

                            break;
                        }
                        case "open": {
                            if (NeverBuy.getInstance().getServer().isServerOpened()) {
                                ChatUtility.sendMessage(new LiteralText("")
                                        .append(new LiteralText("Ошибка!").formatted(Formatting.RED))
                                        .append(" Сервер уже ")
                                        .append(new LiteralText("открыт").formatted(Formatting.RED))
                                        .append(", напишите ")
                                        .append(new LiteralText(".server connect").formatted(Formatting.GOLD))
                                        .append(" в другой сессии игры, чтобы подключиться к нему!"));
                                break;
                            }

                            CompletableFuture.runAsync(() -> {
                                try {
                                    NeverBuy.getInstance().getServer().run();
                                } catch (Exception e) {
                                    ChatUtility.sendMessage(new LiteralText("Ошибка при запуске сервера!").formatted(Formatting.RED));
                                    e.printStackTrace();
                                }
                            });

                            break;
                        }
                        case "disconnect": {
                            if (!NeverBuy.getInstance().getClient().isOpened()) {
                                ChatUtility.sendMessage(new LiteralText("Ошибка! Вы не подключены к серверу.").formatted(Formatting.RED));
                                break;
                            }

                            CompletableFuture.runAsync(() -> {
                                try {
                                    NeverBuy.getInstance().getClient().disconnect();
                                    ChatUtility.sendMessage(new LiteralText("Вы успешно ")
                                            .append(new LiteralText("отключились").formatted(Formatting.YELLOW))
                                            .append(" от сервера!"));
                                } catch (Exception e) {
                                    ChatUtility.sendMessage(new LiteralText("Ошибка при отключении от сервера!").formatted(Formatting.RED));
                                }
                            });

                            break;
                        }
                        case "close": {
                            if (!NeverBuy.getInstance().getServer().isServerOpened()) {
                                ChatUtility.sendMessage(new LiteralText("Ошибка! Сервер уже закрыт.").formatted(Formatting.RED));
                                break;
                            }

                            CompletableFuture.runAsync(() -> {
                                try {
                                    NeverBuy.getInstance().getServer().stop();
                                    ChatUtility.sendMessage(new LiteralText("Сервер успешно ")
                                            .append(new LiteralText("закрыт").formatted(Formatting.RED))
                                            .append("!"));
                                } catch (Exception e) {
                                    ChatUtility.sendMessage(new LiteralText("Ошибка при закрытии сервера!").formatted(Formatting.RED));
                                }
                            });

                            break;
                        }
                        case "test": {
                            if (!NeverBuy.getInstance().getClient().isOpened()) {
                                ChatUtility.sendMessage(
                                        new TextBuilder()
                                                .append("Вы ")
                                                .append("не подключены", Formatting.RED)
                                                .append(" к серверу с этой сессии!")
                                                .build()
                                );
                                return;
                            }

                            String testMessage = RandomStringUtils.randomAlphabetic(10);

                            JsonObject object = new JsonObject();
                            object.addProperty("action", "test");
                            object.addProperty("text", testMessage);
                            NeverBuy.getInstance().getClient().sendMessage(object.toString());

                            ChatUtility.sendMessage(
                                    new TextBuilder()
                                            .append("Отправил \"")
                                            .append(testMessage, Formatting.GREEN)
                                            .append("\" на сервер!")
                                            .build()
                            );

                            break;
                        }
                        default:
                            break;
                    }
                }
            }
        });

/*        NeverAPI.getApi().getCommandManager().registerCommand(
                new Command("server", ".server [open/connect/disconnect/close]",
                        new Argument("open", s -> s.equalsIgnoreCase(".server ")),
                        new Argument("connect", s -> s.equalsIgnoreCase(".server ")),
                        new Argument("disconnect", s -> s.equalsIgnoreCase(".server ")),
                        new Argument("close", s -> s.equalsIgnoreCase(".server "))) {

                    @Override
                    public void execute(String... strings) {
                        try {
                            if (strings.length < 2) {
                                Text text = new TextBuilder()
                                        .append("Вы ")
                                        .append("неправильно", Formatting.RED)
                                        .append(" написали команду!")
                                        .append("Правильное использование:\n")
                                        .append(this.getUsage())
                                        .build();

                                ChatUtility.sendMessage(text);

                                return;
                            }

                            String action = strings[1];

                            switch (action.toLowerCase()) {
                                case "open": {
                                    if (Client.isServerOpen("localhost", 8080)) {
                                        Text text = new TextBuilder()
                                                .append("Сервер уже ")
                                                .append("открыт!", Formatting.RED)
                                                .append(" Откройте новую сессию игры чтобы подключиться к нему!")
                                                .build();

                                        ChatUtility.sendMessage(text);
                                        break;
                                    }

                                    server.start(8080);
                                    break;
                                }
                                case "connect": {
                                    if (!Client.isServerOpen("localhost", 8080)) {
                                        Text text = new TextBuilder()
                                                .append("Сервер ")
                                                .append("закрыт!", Formatting.RED)
                                                .append(" Откройте сервер командой ")
                                                .append(".server open", Formatting.GOLD)
                                                .append(" чтобы открыть сервер!")
                                                .build();

                                        ChatUtility.sendMessage(text);
                                        break;
                                    }

                                    if (server.isServerOpened()) {
                                        Text text = new TextBuilder()
                                                .append("На этой сессии ")
                                                .append("открыт", Formatting.RED)
                                                .append(" сервер!")
                                                .append(" Напишите ")
                                                .append(".server connect", Formatting.GOLD)
                                                .append(" в другой сессии чтобы подключиться к нему!")
                                                .build();

                                        ChatUtility.sendMessage(text);
                                        break;
                                    }

                                    client.start("localhost", 8080);
                                    break;
                                }
                                case "disconnect": {
                                    if (!client.isConnected()) {
                                        Text text = new TextBuilder()
                                                .append("Вы ")
                                                .append("не подключены", Formatting.RED)
                                                .append(" к серверу в этой сессии!")
                                                .build();

                                        ChatUtility.sendMessage(text);
                                        break;
                                    }

                                    client.disconnect();
                                    break;
                                }
                                case "close": {
                                    if (!server.isServerOpened()) {
                                        Text text = new TextBuilder()
                                                .append("У вас ")
                                                .append("не запущен", Formatting.RED)
                                                .append(" сервер в этой сессии!")
                                                .build();

                                        ChatUtility.sendMessage(text);
                                        break;
                                    }

                                    server.close();
                                    break;
                                }
                                default:
                                    break;
                            }
                        } catch (Exception e) {
                            ChatUtility.sendMessage("Произошла непредвиденная ошибка: " + e);
                            e.printStackTrace(System.err);
                        }
                    }
                }
        );*/

        NeverAPI.getApi().getCommandManager().registerCommand(new Command("discordstatus", ".discordstatus [status/clear]",
                new Argument("status", s -> s.equalsIgnoreCase(".discordstatus ")),
                new Argument("clear", s -> s.equalsIgnoreCase(".discordstatus "))) {
            @Override
            public void execute(String... strings) {
                String[] args = Arrays.copyOfRange(strings, 1, strings.length);

                String combined = String.join(" ", args);

                if (combined.equalsIgnoreCase("clear")) {
                    Discord.customDiscordState = "";
                    ChatUtility.sendMessage("Успешно очистил ваш статус в дискорде!");
                } else {
                    Discord.customDiscordState = combined;
                    ChatUtility.sendMessage(new TextBuilder()
                            .append("Успешно установил статус: ")
                            .append("\"")
                            .append(combined, Formatting.GREEN)
                            .append("\"")
                            .build());
                }
            }
        });
    }

}
