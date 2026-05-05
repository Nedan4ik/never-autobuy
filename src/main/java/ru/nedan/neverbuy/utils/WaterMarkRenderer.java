package ru.nedan.neverbuy.utils;

import lombok.experimental.UtilityClass;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import ru.nedan.neverapi.gl.Scissor;
import ru.nedan.neverapi.math.FloatRectangle;
import ru.nedan.neverapi.math.MathUtils;
import ru.nedan.neverapi.shader.Blur;
import ru.nedan.neverapi.shader.ColorUtility;
import ru.nedan.neverapi.shader.Rounds;
import ru.nedan.neverbuy.font.Font;
import ru.nedan.neverbuy.font.Fonts;
import ru.nedan.neverbuy.interfaces.ab.render.util.CheckboxRenderer;

import java.awt.*;

// TODO: ВРЕМЕННО УТИЛИТА

@UtilityClass
public class WaterMarkRenderer {

    public void render() {
        Font f = Fonts.BenzinMedium.get(20);
        Font f1 = Fonts.BenzinMedium.get(18);
        MinecraftClient mc = MinecraftClient.getInstance();

        PlayerListEntry playerListEntry = mc.player.networkHandler.getPlayerListEntry(mc.player.getUuid());

        if (playerListEntry == null) return;

        long ping = playerListEntry.getLatency();;
        String fpsText = MathUtils.getFps() + " fps";
        String pingText = ping + " ms";

        float neverBuyWidth = f.getWidth("NeverBuy");
        float fpsWidth = f1.getWidth(fpsText);
        float pingWidth = f1.getWidth(pingText);

        FloatRectangle positions = new FloatRectangle(15, 15, 25 + neverBuyWidth + fpsWidth + pingWidth + 8, 17);

        Blur.register(() -> Rounds.drawRound(positions.x, positions.y, positions.width, positions.height, 6, Color.WHITE));
        Blur.draw(24, ColorUtility.getColorComps(new Color(0x717171)));

        drawSmoothText(f, "NeverBuy", positions.x + 4, positions.y + 4, -1, 0xff000000 | 0xFF80D9, 1500L);

        float separatorX = positions.x + neverBuyWidth + 9;
        drawSeparator(separatorX, positions.y, positions.height);

        separatorX += 5;
        drawScissoredText(f1, fpsText, separatorX, positions.y + 5, fpsWidth);

        separatorX += fpsWidth + 7;
        drawSeparator(separatorX, positions.y, positions.height);

        separatorX += 5;
        drawScissoredText(f1, pingText, separatorX, positions.y + 5, pingWidth);
    }

    private void drawSeparator(float x, float y, float height) {
        Identifier identifier = ImageRenderer.loadOrGetTexture(null, "separator");
        CheckboxRenderer.drawImage(identifier, x, y + 3, 1, height - 6, -1);
    }

    private void drawScissoredText(Font font, String text, float x, float y, float width) {
        Scissor.push();
        Scissor.setFromComponentCoordinates(x, y - 2, width + 2, 12);
        font.draw(text, x, y, -1);
        Scissor.pop();
    }

    private void drawSmoothText(Font font, String text, float x, float y, int colorStart, int colorEnd, long animationDuration) {
        float gradientX = x;
        long currentTime = System.currentTimeMillis();

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            float letterWidth = font.getWidth(String.valueOf(c));

            float animationProgress = (float) ((currentTime + i * (animationDuration / text.length())) % animationDuration) / (float) animationDuration;

            float progress;
            if (animationProgress < 0.5f) {
                progress = animationProgress * 2.0f;
            } else {
                progress = 1.0f - (animationProgress - 0.5f) * 2.0f;
            }

            float interpolation = MathHelper.clamp(progress, 0.0f, 1.0f);
            int gradientColor = ColorUtility.interpolateColor(colorStart, colorEnd, interpolation);
            font.draw(String.valueOf(c), gradientX, y, gradientColor);
            gradientX += letterWidth + 0.1f;
        }
    }

}
