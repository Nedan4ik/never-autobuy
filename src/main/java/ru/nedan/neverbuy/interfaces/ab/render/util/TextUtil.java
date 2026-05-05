package ru.nedan.neverbuy.interfaces.ab.render.util;

import java.util.Arrays;
import java.util.List;

public class TextUtil {

    private final List<String> texts;
    private final int delay;

    public String output = "";

    public TextUtil(int delay, String... texts) {
        this.texts = Arrays.asList(texts);
        this.delay = delay;
        start();
    }

    public void start() {
        new Thread(() -> {
            try {
                int index = 0;
                while (true) {
                    for (int i = 0; i < texts.get(index).length(); i++) {
                        output += texts.get(index).charAt(i);
                        Thread.sleep(100);
                    }
                    Thread.sleep(delay);
                    for (int i = output.length(); i >= 0; i--) {
                        output = output.substring(0, i);
                        Thread.sleep(70);
                    }
                    if (index >= texts.size() - 1) {
                        index = 0;
                    }
                    index += 1;
                    Thread.sleep(delay);
                }
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }).start();
    }

}
