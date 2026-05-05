package ru.nedan.neverbuy.interfaces.ab.render.impl;

import lombok.Getter;
import net.minecraft.client.util.math.MatrixStack;
import ru.nedan.neverapi.animation.Animation;
import ru.nedan.neverapi.animation.util.Easings;
import ru.nedan.neverapi.gl.Scissor;
import ru.nedan.neverapi.math.FloatRectangle;
import ru.nedan.neverapi.shader.Blur;
import ru.nedan.neverapi.shader.Rounds;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.font.Font;
import ru.nedan.neverbuy.font.Fonts;
import ru.nedan.neverbuy.interfaces.ab.render.Renderer;
import ru.nedan.neverbuy.interfaces.ab.render.util.ABItemRenderer;
import ru.nedan.neverbuy.interfaces.ab.render.util.InputRenderer;
import ru.nedan.neverbuy.items.CollectItem;
import ru.nedan.neverbuy.utils.Pair;

import java.awt.*;
import java.math.BigDecimal;

public class LeftBoardRenderer extends Renderer {
    @Getter
    private static LeftBoardRenderer instance;
    private float x, y, width, height;

    private final Animation scale = new Animation();
    private InputRenderer nameRenderer, buyPriceRenderer, sellPriceRenderer;
    private CollectItem activeABItem;

    public LeftBoardRenderer() {
        instance = this;
        scale.animate(1, 0.4, Easings.BACK_OUT);
    }

    @Override
    public void init() {
        x = abWindow.x - 140;
        y = abWindow.y;
        width = 130;
        height = 95;

        nameRenderer = new InputRenderer(new FloatRectangle(x + 28, y + 21, width - 32, 14), "Название предмета", false, 16, (string -> {
            activeABItem.setName(string);
        }), (string) -> true);

        buyPriceRenderer = new InputRenderer(new FloatRectangle(x + 4, y + 40, width - 8, 12), "Цена покупки", true, (string) -> {
            if (string.isEmpty()) string = "0";

            Pair<BigDecimal, BigDecimal> old = NeverBuy.getInstance().getAutoBuy().getPriceMap().getPrice(activeABItem);
            BigDecimal price = new BigDecimal(string);

            NeverBuy.getInstance().getAutoBuy().getPriceMap().putPrice(activeABItem, price, old.getRight());
        }, Character::isDigit);

        sellPriceRenderer = new InputRenderer(new FloatRectangle(x + 4, y + 64, width - 8, 12), "Цена продажи", true, (string) -> {
            if (string.isEmpty()) string = "0";

            Pair<BigDecimal, BigDecimal> old = NeverBuy.getInstance().getAutoBuy().getPriceMap().getPrice(activeABItem);
            BigDecimal price = new BigDecimal(string);

            NeverBuy.getInstance().getAutoBuy().getPriceMap().putPrice(activeABItem, old.getLeft(), price);
        }, Character::isDigit);

        if (activeABItem != null) {
            nameRenderer.text = activeABItem.getName();
            Pair<BigDecimal, BigDecimal> old = NeverBuy.getInstance().getAutoBuy().getPriceMap().getPrice(activeABItem);

            buyPriceRenderer.text = old.getLeft().toString();
            sellPriceRenderer.text = old.getRight().toString();
        }
    }

    public void setActiveItem(CollectItem abItem) {
        if (abItem == null) {
            activeABItem = null;
            return;
        }

        nameRenderer.text = abItem.getName();

        Pair<BigDecimal, BigDecimal> old = NeverBuy.getInstance().getAutoBuy().getPriceMap().getPrice(abItem);

        if (old == null) {
            System.out.println("NULL OBJ: " + abItem);
            return;
        }

        buyPriceRenderer.text = old.getLeft().toString();
        sellPriceRenderer.text = old.getRight().toString();

        activeABItem = abItem;
    }

    @Override
    public void render(MatrixStack matrixStack) {
        renderBoard();
    }

    @Override
    public void charTyped(char codePoint) {
        buyPriceRenderer.charTyped(codePoint);
        sellPriceRenderer.charTyped(codePoint);
    }

    @Override
    public void keyPressed(int keyCode) {
        buyPriceRenderer.keyPressed(keyCode);
        sellPriceRenderer.keyPressed(keyCode);
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        buyPriceRenderer.mouseClicked(mouseX, mouseY, button);
        sellPriceRenderer.mouseClicked(mouseX, mouseY, button);
    }

    private void renderBoard() {
        if (activeABItem == null) return;

        Blur.register(() -> Rounds.drawRound(x, y, width, height, 16, Color.WHITE));

        Scissor.push();
        Scissor.setFromComponentCoordinates(x, y, width, height);

        Font f = Fonts.Cygra.get(14);

        String text = "Изменить параметры предмета";

        f.draw(text, x + (width - f.getWidth(text)) / 2f, y + 4, -1);

        Blur.register(() -> Rounds.drawRound(x + 4, y + 16, 20, 20, 8, Color.WHITE));

        Rounds.drawRoundedOutline(x + 3, y + 15, 22, 22, 8, 1.2f, Color.WHITE);

        ABItemRenderer.renderItem(activeABItem.getStack(), x + 6, y + 18);

        nameRenderer.render();
        buyPriceRenderer.render();
        sellPriceRenderer.render();

        Scissor.pop();
    }

    private double getScale() {
        return scale.getValue() * abWindow.scale.getValue();
    }
}
