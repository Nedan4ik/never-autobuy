package ru.nedan.neverbuy.connection;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Formatting;
import ru.nedan.neverapi.NeverAPI;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.TextBuilder;
import ru.nedan.neverbuy.event.EventLine;

import java.io.*;
import java.net.*;

public class Client {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private Socket socket;
    private PrintWriter out;

    public void start(String host, int port) throws IOException {
        socket = new Socket(host, port);

        ChatUtility.sendMessage(new TextBuilder()
                .append("Успешно", Formatting.GREEN)
                .append(" подключился к серверу!")
                .build());

        out = new PrintWriter(socket.getOutputStream(), true);

        new Thread(this::listenServer).start();
    }

    public boolean isConnected() {
        return socket != null && socket.isConnected() && !socket.isClosed();
    }

    private void listenServer() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                onServerMessage(line);
            }
        } catch (IOException e) {
        }
    }

    public void disconnect() {
        try {
            if (out != null) {
                out.close();
            }
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            if (mc.player != null) {
                ChatUtility.sendMessage(new TextBuilder()
                        .append("Вы ")
                        .append("успешно", Formatting.GREEN)
                        .append(" отключились от сервера!")
                        .build());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Метод обработки сообщений, пришедших от сервера
     */
    private void onServerMessage(String line) {
        NeverAPI.getApi().getEventBus().post(new EventLine(line, true));
    }

    public void sendMessage(String message) {
        out.println(message);
    }

    public static boolean isServerOpen(String host, int port) {
        try (Socket ignored = new Socket(host, port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
