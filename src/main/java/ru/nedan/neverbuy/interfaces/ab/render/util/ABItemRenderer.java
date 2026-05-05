package ru.nedan.neverbuy.interfaces.ab.render.util;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import ru.nedan.neverapi.gl.Scale;
import ru.nedan.neverapi.math.FloatRectangle;
import ru.nedan.neverapi.shader.ColorUtility;
import ru.nedan.neverapi.shader.Rounds;
import ru.nedan.neverbuy.interfaces.ab.render.Renderer;
import ru.nedan.neverbuy.items.CollectItem;

import java.awt.*;

public class ABItemRenderer extends Renderer {

    public final FloatRectangle positions;
    public final CollectItem abItem;

    public ABItemRenderer(CollectItem abItem, FloatRectangle positions) {
        this.abItem = abItem;
        this.positions = positions;
    }

    @Override
    public void render() {
        Rounds.drawRound(positions.x, positions.y, positions.width, positions.height, 8, ColorUtility.injectAlpha(new Color(0x242424), 0.6f));
        Scale.renderScaled(() -> {
            renderItem(abItem.getStack(), positions.x + 3, positions.y + 3);
        }, positions, 1.1);

        Rounds.drawRoundedOutline(positions.x - 1, positions.y - 1, positions.width + 2, positions.height + 2, 8, 1.2f, Color.WHITE);
    }

    public static void renderItem(ItemStack itemStack, float x, float y) {
        MinecraftClient mc = MinecraftClient.getInstance();
        RenderSystem.pushMatrix();
        RenderSystem.enableDepthTest();

        RenderSystem.translated(x, y, 0);

        mc.getItemRenderer().renderGuiItemIcon(itemStack, 0, 0);
        mc.getItemRenderer().renderGuiItemOverlay(mc.textRenderer, itemStack, 0, 0);

        RenderSystem.disableDepthTest();
        RenderSystem.popMatrix();
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
    }
}
