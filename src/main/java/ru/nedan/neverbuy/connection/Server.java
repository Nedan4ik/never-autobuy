package ru.nedan.neverbuy.connection;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Formatting;
import net.minecraft.util.registry.Registry;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.TextBuilder;
import ru.nedan.neverbuy.Utils;
import ru.nedan.neverbuy.autobuy.AutoBuy;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * @author nedan
 * @since 20.04.2025
 * p.s. Класс для принятия позиции игрока и в последующем создания региона
 */

public class Server {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private ServerSocket serverSocket;
    private PrintWriter out;
    private boolean opened;
    boolean isInRealNames;

    public void start(int port) throws IOException {
        serverSocket = new ServerSocket(port);

        ChatUtility.sendMessage(new TextBuilder()
                .append("Сервер успешно ")
                .append("открыт!", Formatting.GREEN)
                .build());

        CompletableFuture.runAsync(() -> {
            while (true) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    handleClient(clientSocket);
                } catch (IOException ignored) {
                }
            }
        });
    }

    public boolean isServerOpened() {
        return serverSocket != null && !serverSocket.isClosed();
    }

    public void close() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();

                ChatUtility.sendMessage(new TextBuilder()
                        .append("Сервер ")
                        .append("успешно", Formatting.GREEN)
                        .append(" закрыт!")
                        .build());
            }
        } catch (IOException e) {
            e.printStackTrace(System.err);
        }
    }

    public void send(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    private void handleClient(Socket clientSocket) {
        new Thread(() -> {
            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                    PrintWriter writer = new PrintWriter(clientSocket.getOutputStream(), true)
            ) {
                this.out = writer;

                String line;
                while ((line = in.readLine()) != null) {
                    String finalLine = line;
                    mc.execute(() -> handleMessage(finalLine));
                }
            } catch (IOException ignored) {
            }
        }).start();
    }

    private void handleMessage(String line) {
        JsonObject object = new JsonParser().parse(line).getAsJsonObject();

        String action = object.get("action").getAsString();

        if (mc.world == null) {
            if (action.equalsIgnoreCase("check"))
                send("false");

            return;
        }

        switch (action.toLowerCase()) {
            case "check": {
                String seller = object.get("seller").getAsString();
                int price = object.get("price").getAsInt();
                int count = object.get("count").getAsInt();
                String name = object.get("name").getAsString();
                int slotId = object.get("slotId").getAsInt();

                if (mc.currentScreen instanceof GenericContainerScreen) {
                    GenericContainerScreen screen = (GenericContainerScreen) mc.currentScreen;

                    List<Slot> slots = new ArrayList<>(screen.getScreenHandler().slots);

                    boolean flag = slots.stream()
                            .anyMatch(slot -> {
                                ItemStack stack = slot.getStack();

                                if (stack.isEmpty()) return false;

                                String itemName = Registry.ITEM.getId(stack.getItem()).toString().replace("minecraft:", "");

                                return Utils.getSeller(stack).equals(seller) &&
                                        Utils.getPrice(stack) == price &&
                                        stack.getCount() == count &&
                                        name.equals(itemName);
                            });

                    send("CHECKED|" + flag + "|" + slotId);
                } else {
                    send("CHECKED|false|" + slotId);
                }

                break;
            }
            case "chat":
            {
                String message = object.get("message").getAsString();
                mc.player.sendChatMessage(message);

                if (message.startsWith("/ah"))
                    isInRealNames = false;

                break;
            }
            case "windowclick": {
                int slot = object.get("slot").getAsInt();

                if (mc.currentScreen instanceof GenericContainerScreen) {
                    mc.interactionManager.clickSlot(((GenericContainerScreen) mc.currentScreen).getScreenHandler().syncId, slot, 0, SlotActionType.PICKUP, mc.player);
                }
                break;
            }
            case "antiafk": {
                mc.player.jump();
                break;
            }
            case "closewindow": {
                mc.player.closeScreen();
                break;
            }
            case "checkcondition": {
                String what = object.get("what").getAsString();

                if (what.equalsIgnoreCase("currentScreen")) {
                    boolean bl = mc.currentScreen instanceof GenericContainerScreen;
                    send(bl ? "EXISTS" : "NOTEXISTS");
                } else if (what.equalsIgnoreCase("realnames")) {
                   send(isInRealNames ? "TRUE" : "NOT TRUE");
                }
                break;
            }
        }
    }

}
