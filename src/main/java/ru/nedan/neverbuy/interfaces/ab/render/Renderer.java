package ru.nedan.neverbuy.interfaces.ab.render;

import net.minecraft.client.util.math.MatrixStack;
import ru.nedan.neverbuy.interfaces.ab.ABWindow;

public class Renderer {
    protected ABWindow abWindow;

    public Renderer() {
        abWindow = ABWindow.getInstance();
    }

    public void render(MatrixStack matrixStack) {
    }

    public void render() {
    }

    public void mouseClicked(double mouseX, double mouseY, int button) {
    }

    public void charTyped(char codePoint) {
    }

    public void keyPressed(int keyCode) {
    }

    public void init() {
    }
}
