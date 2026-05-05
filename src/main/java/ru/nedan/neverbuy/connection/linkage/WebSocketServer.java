package ru.nedan.neverbuy.connection.linkage;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.util.concurrent.GlobalEventExecutor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Formatting;
import net.minecraft.util.registry.Registry;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.TextBuilder;
import ru.nedan.neverbuy.Utils;

import java.util.ArrayList;
import java.util.List;

public class WebSocketServer {
    private final int port;
    private static boolean isRunning = false;
    public static final ChannelGroup channels = new DefaultChannelGroup(GlobalEventExecutor.INSTANCE);

    public WebSocketServer(int port) {
        this.port = port;
    }

    private Channel serverChannel;
    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;

    public void run() throws Exception {
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) throws Exception {
                            ChannelPipeline pipeline = ch.pipeline();
                            pipeline.addLast(new HttpServerCodec());
                            pipeline.addLast(new HttpObjectAggregator(65536));
                            pipeline.addLast(new WebSocketServerProtocolHandler("/ws"));
                            pipeline.addLast(new ServerHandler());
                        }
                    });

            serverChannel = bootstrap.bind(port).sync().channel();
            isRunning = true;

            ChatUtility.sendMessage(new LiteralText("Сервер успешно ")
                    .append(new LiteralText("открыт").formatted(Formatting.GREEN))
                    .append("!"));

            serverChannel.closeFuture().sync();
        } finally {
            stop();
        }
    }

    public boolean isServerOpened() {
        return isRunning;
    }

    public static void send(String message) {
        if (!channels.isEmpty()) {
            channels.writeAndFlush(new TextWebSocketFrame(message));
        }
    }

    public void stop() {
        if (isRunning) {
            ChatUtility.sendMessage(new LiteralText("Остановка WebSocket-сервера...").formatted(Formatting.YELLOW));

            channels.close().awaitUninterruptibly();

            if (serverChannel != null) {
                serverChannel.close().awaitUninterruptibly();
                serverChannel = null;
            }

            if (bossGroup != null) {
                bossGroup.shutdownGracefully().awaitUninterruptibly();
                bossGroup = null;
            }
            if (workerGroup != null) {
                workerGroup.shutdownGracefully().awaitUninterruptibly();
                workerGroup = null;
            }

            isRunning = false;
        }
    }
}

class ServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {
    private boolean isInRealNames = false;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (msg instanceof TextWebSocketFrame) {
            String decrypted = msg.text();

            JsonObject object = new JsonParser().parse(decrypted).getAsJsonObject();

            String action = object.get("action").getAsString();

            if (mc.world == null) {
                if (action.equalsIgnoreCase("check"))
                    ctx.channel().writeAndFlush(new TextWebSocketFrame("false"));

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

                        ctx.channel().writeAndFlush(new TextWebSocketFrame("CHECKED|" + flag + "|" + slotId));
                    } else {
                        ctx.channel().writeAndFlush(new TextWebSocketFrame("CHECKED|false|" + slotId));
                    }

                    break;
                }
                case "chat": {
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
                        ctx.channel().writeAndFlush(new TextWebSocketFrame(bl ? "EXISTS" : "NOTEXISTS"));
                    } else if (what.equalsIgnoreCase("realnames")) {
                        ctx.channel().writeAndFlush(new TextWebSocketFrame(isInRealNames ? "TRUE" : "NOT TRUE"));
                    }
                    break;
                }
                case "test": {
                    String text = object.get("text").getAsString();
                    ChatUtility.sendMessage(
                            new TextBuilder()
                                    .append("Тестовое сообщение: \"")
                                    .append(text, Formatting.GREEN)
                                    .append("\"")
                                    .build()
                    );

                    break;
                }
            }

        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        ctx.close();
    }
}
