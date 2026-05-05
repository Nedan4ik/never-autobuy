package ru.nedan.neverbuy.interfaces.ab.render.impl;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import ru.nedan.neverapi.math.FloatRectangle;
import ru.nedan.neverapi.math.MathUtils;
import ru.nedan.neverapi.shader.Blur;
import ru.nedan.neverapi.shader.Rounds;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.font.Font;
import ru.nedan.neverbuy.font.Fonts;
import ru.nedan.neverbuy.interfaces.ab.render.Renderer;
import ru.nedan.neverbuy.interfaces.ab.render.util.ABItemRenderer;
import ru.nedan.neverbuy.interfaces.ab.render.util.TextUtil;
import ru.nedan.neverbuy.items.CollectItem;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class MainRectRenderer extends Renderer {
    private final TextUtil text;
    private final List<ABItemRenderer> renderers = new ArrayList<>();

    public MainRectRenderer() {
        text = new TextUtil(400, " - лучший из лучших!", " - всегда на шаг впереди!", " - легендарен!");
    }

    @Override
    public void init() {
        Font f = Fonts.Cygra.get(24);
        textX = abWindow.x + (abWindow.width - f.getWidth("NeverBuy" + this.text.output)) / 2f;

        renderers.clear();
        float offsetX = 12, offsetY = 28;
        int itemsInRow = 0;

        for (CollectItem collectItem : NeverBuy.getInstance().getAutoBuy().getItems()) {
            ABItemRenderer renderer = new ABItemRenderer(collectItem, new FloatRectangle(abWindow.x + offsetX, abWindow.y + offsetY, 22, 22));
            renderers.add(renderer);

            offsetX += 28;
            itemsInRow++;

            if (itemsInRow >= 11) {
                itemsInRow = 0;
                offsetX = 12;
                offsetY += 28;
            }
        }
    }

    @Override
    public void render(MatrixStack matrixStack) {
        renderMainRect();

        renderers.forEach(Renderer::render);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        renderers.stream()
                .filter(abRenderer -> MathUtils.isHovered(abRenderer.positions))
                .findFirst().ifPresent(renderer -> LeftBoardRenderer.getInstance().setActiveItem(renderer.abItem));
    }

    float textX;

    private void renderMainRect() {
        Blur.register(() -> Rounds.drawRound(abWindow.x, abWindow.y, abWindow.width, abWindow.height, 20, Color.BLACK));

        String text = "NeverBuy" + this.text.output;
        Font f = Fonts.Cygra.get(24);

        float targetX = abWindow.x + (abWindow.width - f.getWidth(text)) / 2f;
        textX += (float) ((targetX - textX) * MathHelper.clamp(MathUtils.deltaTime() * 12, 0, 1));
        f.draw(text, textX, abWindow.y + /*58 - (52 * abWindow.scale.getValue())*/6, -1);
    }
}
