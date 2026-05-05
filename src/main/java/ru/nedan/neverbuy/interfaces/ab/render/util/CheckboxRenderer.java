package ru.nedan.neverbuy.interfaces.ab.render.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;
import ru.nedan.neverapi.animation.Animation;
import ru.nedan.neverapi.animation.util.Easings;
import ru.nedan.neverapi.gl.Scale;
import ru.nedan.neverapi.math.FloatRectangle;
import ru.nedan.neverapi.math.MathUtils;
import ru.nedan.neverapi.shader.Rounds;
import ru.nedan.neverbuy.font.Font;
import ru.nedan.neverbuy.font.Fonts;
import ru.nedan.neverbuy.interfaces.ab.render.Renderer;
import ru.nedan.neverbuy.utils.ImageRenderer;

import java.awt.*;
import java.util.function.Consumer;

import static com.mojang.blaze3d.systems.RenderSystem.disableBlend;
import static com.mojang.blaze3d.systems.RenderSystem.enableBlend;

public class CheckboxRenderer extends Renderer {
    private final Animation scale = new Animation();
    private final FloatRectangle positions;
    private boolean value;
    private final Consumer<Boolean> consumer;
    private final String title;

    public CheckboxRenderer(String title, FloatRectangle positions, boolean startValue, Consumer<Boolean> consumer) {
        this.positions = positions;
        this.value = startValue;
        this.consumer = consumer;
        this.title = title;

        if (startValue) {
            scale.setToValue(1).setValue(1);
        }
    }

    @Override
    public void render() {
        scale.update();
        Rounds.drawRoundedOutline(positions.x, positions.y, positions.width, positions.height, 4, 1.2f, Color.WHITE);

        Font f = Fonts.Cygra.get(positions.width + 2);
        f.draw(title, positions.x + positions.width + 3, positions.y + 1f + (positions.height - f.getHeight()) / 2, -1);

        Scale.renderScaled(() -> {
            Identifier identifier = ImageRenderer.loadOrGetTexture(null, "checkmark");
            ImageRenderer.render(identifier, positions.x + 1, positions.y + 1, positions.width - 2, positions.height - 2, -1);

//            drawImage(CHECK_ICON, positions.x + 1, positions.y + 1, positions.width - 2,  positions.height - 2, -1);
        }, new FloatRectangle(positions.x, positions.y, positions.width, positions.height), scale.getValue());
    }

    public static void drawImage(Identifier image, double x, double y, double width, double height, int color) {
        MinecraftClient mc = MinecraftClient.getInstance();
        enableBlend();
        RenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        RenderSystem.enableDepthTest();
        mc.getTextureManager().bindTexture(image);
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
        disableBlend();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        if (MathUtils.isHovered(positions)) {
            this.value = !this.value;
            this.consumer.accept(this.value);

            if (this.value) {
                this.scale.animate(1, 0.3, Easings.BACK_OUT);
            } else {
                this.scale.animate(0, 0.3, Easings.BACK_IN);
            }
        }
    }
}
