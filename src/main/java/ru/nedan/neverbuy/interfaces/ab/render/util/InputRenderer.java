package ru.nedan.neverbuy.interfaces.ab.render.util;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;
import ru.nedan.neverapi.math.FloatRectangle;
import ru.nedan.neverapi.math.MathUtils;
import ru.nedan.neverapi.shader.ColorUtility;
import ru.nedan.neverapi.shader.Rounds;
import ru.nedan.neverbuy.font.Font;
import ru.nedan.neverbuy.font.Fonts;
import ru.nedan.neverbuy.interfaces.ab.render.Renderer;

import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class InputRenderer extends Renderer {
    public String text = "";
    public int cursorPosition;
    private final Consumer<String> consumer;
    private final Predicate<Character> predicate;
    private final String title;
    private final Font font;
    public FloatRectangle position;
    private boolean focus;
    private final boolean renderTitle;

    public InputRenderer(ru.nedan.neverapi.math.FloatRectangle position, String title, boolean renderTitle, float fontSize, Consumer<String> consumer, Predicate<Character> predicate) {
        this.title = title;
        this.consumer = consumer;
        this.font = Fonts.Cygra.get(fontSize);
        this.position = position;
        this.predicate = predicate;
        this.renderTitle = renderTitle;
    }

    public InputRenderer(FloatRectangle position, String title, boolean renderTitle, Consumer<String> consumer, Predicate<Character> predicate) {
        this(position, title, renderTitle, 14, consumer, predicate);
    }

    @Override
    public void render() {
        float appender = 0;

        if (this.renderTitle) {
            font.draw(title, position.x, position.y, -1);
            appender += font.getHeight() + 1;
        }

        boolean bl = text.isEmpty();
        String textToRender = bl ? title : text;
        Color textColor = bl ? ColorUtility.injectAlpha(Color.WHITE, 0.5f) : Color.WHITE;

        Rounds.drawRound(position.x, position.y + appender, position.width, position.height, 6, new Color(0x181818));
        font.draw(textToRender, position.x + 4, position.y + 1 + appender + (position.height - font.getHeight()) / 2f, textColor.getRGB());

        if (focus) {
            Rounds.drawRoundedOutline(position.x - 1, position.y - 1 + appender, position.width + 2, position.height + 2, 6, 1.2f, Color.WHITE);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int button) {
        float appender = 0;
        if (renderTitle) {
            appender += font.getHeight() + 2;
        }

        focus = MathUtils.isHovered(position.offset(0, appender));
    }

    @Override
    public void keyPressed(int keyCode) {
        if (!focus) return;

        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && text != null && !text.isEmpty()) {
            if (Screen.hasControlDown()) {
                text = "";
            } else {
                text = text.substring(0, text.length() - 1);
            }
            this.consumer.accept(this.text);
        }
    }

    @Override
    public void charTyped(char codePoint) {
        if (!focus) return;

        if (predicate.test(codePoint)) {
            this.text += codePoint;
            this.consumer.accept(this.text);
        }
    }
}
