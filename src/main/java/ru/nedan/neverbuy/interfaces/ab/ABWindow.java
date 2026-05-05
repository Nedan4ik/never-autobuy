package ru.nedan.neverbuy.interfaces.ab;

import lombok.Getter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import ru.nedan.neverapi.animation.Animation;
import ru.nedan.neverapi.animation.util.Easings;
import ru.nedan.neverapi.shader.Blur;
import ru.nedan.neverapi.shader.ColorUtility;
import ru.nedan.neverbuy.interfaces.ab.render.Renderer;
import ru.nedan.neverbuy.interfaces.ab.render.impl.LeftBoardRenderer;
import ru.nedan.neverbuy.interfaces.ab.render.impl.MainRectRenderer;
import ru.nedan.neverbuy.interfaces.ab.render.impl.RightBoardRenderer;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ABWindow extends Screen {
    @Getter
    private static ABWindow instance;

    public final Animation scale = new Animation();

    public float x, y, width, height;
    private final List<Renderer> renderers;

    public ABWindow() {
        super(new LiteralText("A"));
        instance = this;
        scale.setValue(0.31).setToValue(0.31);
        scale.animate(1, 0.4, Easings.BACK_OUT);

        renderers = new ArrayList<>();

        addRenderer(new MainRectRenderer());
        addRenderer(new LeftBoardRenderer());
        addRenderer(new RightBoardRenderer());
    }

    private void addRenderer(Renderer renderer) {
        this.renderers.add(renderer);
    }

    @Override
    protected void init() {
        super.init();
        initScreen();
    }

    void initScreen() {
        width = 330;
        height = 210;

        Window window = MinecraftClient.getInstance().getWindow();
        x = (window.getScaledWidth() - width) / 2f;
        y = (window.getScaledHeight() - height) / 2f;

        renderers.forEach(Renderer::init);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        scale.update();

        Blur.draw(14, ColorUtility.getColorComps(new Color(0x717171)));
        renderers.forEach(renderer -> renderer.render(matrices));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        renderers.forEach(renderer -> renderer.mouseClicked(mouseX, mouseY, button));

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        renderers.forEach(renderer -> renderer.charTyped(chr));

        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        renderers.forEach(renderer -> renderer.keyPressed(keyCode));
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

//    @Override
//    public void onClose() {
//        scale.animate(0, 0.4, Easings.BACK_IN);
//    }
}
