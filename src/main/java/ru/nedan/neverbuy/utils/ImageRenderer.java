package ru.nedan.neverbuy.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import lombok.experimental.UtilityClass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;
import ru.nedan.neverapi.shader.ColorUtility;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

@UtilityClass
public class ImageRenderer {
    private static final Map<String, Identifier> cache = new HashMap<>();

    static {
        // REGISTER TEXTURES

        loadOrGetTexture(ImageRenderer.class.getResourceAsStream("/assets/neverbuy/icons/checkmark.png"), "checkmark");
        loadOrGetTexture(ImageRenderer.class.getResourceAsStream("/assets/neverbuy/icons/separator.png"), "separator");
//        loadOrGetTexture(toByteArray(ImageRenderer.class.getResourceAsStream("/assets/neverbuy/icons/checkmark.png")), "checkmark");
    }

    public static Identifier loadOrGetTexture(InputStream input, String name) {
        if (cache.containsKey(name)) {
            return cache.get(name);
        }

        try {
            NativeImage image = NativeImage.read(input);
            NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
            Identifier id = MinecraftClient.getInstance().getTextureManager().registerDynamicTexture(name, texture);
            cache.put(name, id);
            return id;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void render(Identifier textureId, float x, float y, float width, float height, int color) {
        if (textureId == null) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        RenderSystem.enableDepthTest();
        mc.getTextureManager().bindTexture(textureId);
        RenderSystem.color4f(1.0f, 1.0f, 1.0f, 1.0f);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(GL11.GL_POLYGON, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT);
        bufferBuilder.vertex(x, y + height, 0).color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, color >>> 24).texture(0, 1 - 0.01f).light(0, 240).next();
        bufferBuilder.vertex(x + width, y + height, 0).color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, color >>> 24).texture(1, 1 - 0.01f).light(0, 240).next();
        bufferBuilder.vertex(x + width, y, 0).color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, color >>> 24).texture(1, 0).light(0, 240).next();
        bufferBuilder.vertex(x, y, 0).color((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, color >>> 24).texture(0, 0).light(0, 240).next();
        tessellator.draw();
        RenderSystem.disableDepthTest();
        RenderSystem.disableBlend();
    }

    public static void clearCache() {
        cache.clear();
    }
}