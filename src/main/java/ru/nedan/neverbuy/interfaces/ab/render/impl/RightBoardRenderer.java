package ru.nedan.neverbuy.interfaces.ab.render.impl;

import net.minecraft.client.util.math.MatrixStack;
import ru.nedan.neverapi.math.FloatRectangle;
import ru.nedan.neverapi.shader.Blur;
import ru.nedan.neverapi.shader.Rounds;
import ru.nedan.neverbuy.config.Setting;
import ru.nedan.neverbuy.config1.GlobalConfig;
import ru.nedan.neverbuy.font.Font;
import ru.nedan.neverbuy.font.Fonts;
import ru.nedan.neverbuy.interfaces.ab.render.Renderer;
import ru.nedan.neverbuy.interfaces.ab.render.util.CheckboxRenderer;
import ru.nedan.neverbuy.interfaces.ab.render.util.InputRenderer;

import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class RightBoardRenderer extends Renderer {

    private FloatRectangle positions;
    private final List<Renderer> renderers = new ArrayList<>();

    @Override
    public void init() {
        positions = new FloatRectangle(abWindow.x + abWindow.width + 10, abWindow.y, 145, abWindow.height);

        renderers.clear();

        float offset = 24;

        for (Setting<?> setting : GlobalConfig.getSettings()) {
            FloatRectangle floatRectangle = new FloatRectangle(positions.x + 2, positions.y + offset, positions.width - 4, 14);

            if (setting.getValue() instanceof String) {
                InputRenderer inputRenderer = new InputRenderer(floatRectangle, setting.getName(), false, 14, setting::setValue, (character -> true));
                inputRenderer.text = setting.getValueAs(String.class);
                renderers.add(inputRenderer);
            } else if (setting.getValue() instanceof Number) {
                InputRenderer inputRenderer = new InputRenderer(floatRectangle, setting.getName(), false, 14, string -> {
                    if (string.isEmpty()) string = "0";
                    setting.setValue(new BigDecimal(string));
                }, (Character::isDigit));

                inputRenderer.text = String.valueOf(setting.getValue());

                renderers.add(inputRenderer);
            } else if (setting.getValue() instanceof Boolean) {
                floatRectangle = new FloatRectangle(floatRectangle.x, floatRectangle.y, 14, 14);
                CheckboxRenderer checkboxRenderer = new CheckboxRenderer(setting.getName(), floatRectangle, setting.getValueAs(Boolean.class), (setting::setValue));
                renderers.add(checkboxRenderer);
            }

            offset += 20;
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        renderers.forEach(renderer -> renderer.mouseClicked(mouseX, mouseY, button));
    }

    @Override
    public void keyPressed(int keyCode) {
        renderers.forEach(renderer -> renderer.keyPressed(keyCode));
    }

    @Override
    public void charTyped(char codePoint) {
        renderers.forEach(renderer -> renderer.charTyped(codePoint));
    }

    @Override
    public void render(MatrixStack matrixStack) {
        Blur.register(() -> Rounds.drawRound(positions.x, positions.y, positions.width, positions.height, 16, Color.WHITE));

        float x = positions.x;
        float y = positions.y;
        float width = positions.width;

        Font f = Fonts.Cygra.get(22);

        String text = "Настройки";

        f.draw(text, x + (width - f.getWidth(text)) / 2f, y + 4, -1);

        renderers.forEach(Renderer::render);
    }
}
