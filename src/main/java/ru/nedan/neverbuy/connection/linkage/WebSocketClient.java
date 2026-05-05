package ru.nedan.neverbuy.connection.linkage;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.*;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Formatting;
import ru.nedan.neverapi.NeverAPI;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverbuy.event.EventLine;

import java.net.URI;

public class WebSocketClient implements AutoCloseable {

    private final String uri;
    private WebSocketClientHandshaker handshaker;
    private Channel channel;

    public WebSocketClient(String uri) {
        this.uri = uri;
    }

    public void connect() throws Exception {
        URI websocketURI = new URI(uri);
        String scheme = websocketURI.getScheme();
        String host = websocketURI.getHost();
        int port = websocketURI.getPort() == -1 ? (scheme.equals("wss") ? 443 : 80) : websocketURI.getPort();

        boolean ssl = "wss".equalsIgnoreCase(scheme);
        final SslContext sslCtx = ssl ? SslContextBuilder.forClient().build() : null;

        EventLoopGroup group = new NioEventLoopGroup();
        Bootstrap bootstrap = new Bootstrap();
        bootstrap.group(group)
                .channel(NioSocketChannel.class)
                .option(ChannelOption.SO_RCVBUF, 1048576)
                .option(ChannelOption.SO_SNDBUF, 1048576)
                .handler(new ChannelInitializer<Channel>() {
                    @Override
                    protected void initChannel(Channel ch) {
                        ChannelPipeline pipeline = ch.pipeline();
                        if (sslCtx != null) {
                            pipeline.addLast(sslCtx.newHandler(ch.alloc(), host, port));
                        }
                        pipeline.addLast(new HttpClientCodec());
                        pipeline.addLast(new HttpObjectAggregator(8192));
                        pipeline.addLast(new WebSocketClientHandler());
                    }
                });

        channel = bootstrap.connect(host, port).sync().channel();

        handshaker = WebSocketClientHandshakerFactory.newHandshaker(
                websocketURI, WebSocketVersion.V13, null, true,
                new DefaultHttpHeaders().add("username", System.getenv("computername")), 1048576);

        handshaker.handshake(channel).sync();
        Runtime.getRuntime().addShutdownHook(new Thread(group::shutdownGracefully));
        ChatUtility.sendMessage(new LiteralText("Вы успешно подключились к серверу!").formatted(Formatting.GREEN));
    }

    public void sendMessage(Object object) {
        System.out.println("Отправка: " + object + " (" + object.getClass().getName() + ")");

        if (channel != null && channel.isOpen()) {
            WebSocketFrame frame;

            if (object instanceof String) {
                String encrypt = (String) object;
                frame = new TextWebSocketFrame(encrypt);
            } else if (object instanceof ByteBuf) {
                frame = new BinaryWebSocketFrame((ByteBuf) object);
            } else {
                System.err.println("Неподдерживаемый тип сообщения: " + object.getClass().getName());
                return;
            }

            channel.writeAndFlush(frame).addListener(future -> {
                if (!future.isSuccess()) {
                    System.err.println("Ошибка при отправке: " + future.cause());
                }
            });
        }
    }

/*    public void send(JsonObject object) {
        if (channel != null && channel.isOpen()) {
            WebSocketFrame frame = new TextWebSocketFrame(object.toString());
            channel.writeAndFlush(frame);
        }
    }

    public void sendAction(String action, int messageId) {
        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("isAction", true);
        jsonObject.addProperty("action", action);
        jsonObject.addProperty("messageId", messageId);

        send(jsonObject);
    }

    public void send(String message) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("isAction", false);
        jsonObject.addProperty("message", message);
        jsonObject.addProperty("from", NeverBuyCore.getInstance().activeUser.getName());
        jsonObject.addProperty("messageId", random.nextInt(Integer.MAX_VALUE));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss");
        String formattedTime = LocalDateTime.now(ZoneId.of("Europe/Moscow")).format(formatter);
        jsonObject.addProperty("time", formattedTime);
        jsonObject.addProperty("replies", -1);

        this.send(jsonObject);
    }

    public void sendWithReply(String message, int messageId) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("isAction", false);
        jsonObject.addProperty("message", message);
        jsonObject.addProperty("from", NeverBuyCore.getInstance().activeUser.getName());
        jsonObject.addProperty("messageId", random.nextInt(Integer.MAX_VALUE));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss");
        String formattedTime = LocalDateTime.now(ZoneId.of("Europe/Moscow")).format(formatter);
        jsonObject.addProperty("time", formattedTime);
        jsonObject.addProperty("replies", messageId);

        this.send(jsonObject);
    }*/

    public void close() {
        if (channel != null) {
            channel.writeAndFlush(new CloseWebSocketFrame());
            channel.closeFuture().syncUninterruptibly();
        }
    }

    public boolean isOpened() {
        return this.channel != null && this.channel.isOpen();
    }

    public void disconnect() {
        if (channel != null && channel.isOpen()) {
            channel.writeAndFlush(new CloseWebSocketFrame()).addListener(ChannelFutureListener.CLOSE);
            channel.closeFuture().syncUninterruptibly();
        }
    }

    private class WebSocketClientHandler extends SimpleChannelInboundHandler<Object> {

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, Object msg) throws Exception {
            if (!handshaker.isHandshakeComplete()) {
                handshaker.finishHandshake(ctx.channel(), (FullHttpResponse) msg);
                return;
            }

            if (msg instanceof FullHttpResponse) {
                FullHttpResponse response = (FullHttpResponse) msg;

                throw new IllegalStateException("Unexpected FullHttpResponse: " + response);
            }

            if (msg instanceof TextWebSocketFrame) {
                TextWebSocketFrame textFrame = (TextWebSocketFrame) msg;

                String text = textFrame.text();
                NeverAPI.getApi().getEventBus().post(new EventLine(text, true));
            }
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            cause.printStackTrace();
        }
    }
}
