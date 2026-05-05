package ru.nedan.neverbuy.config1;

import lombok.Getter;
import ru.nedan.neverbuy.config.Setting;

import java.util.ArrayList;
import java.util.List;

public class GlobalConfig {
    @Getter
    private static final List<Setting<?>> settings = new ArrayList<>();

    public static native void loadConfig(String string);

    static {
        settings.add(new Setting<>("Задержка обновления", (Number) 1500));
        settings.add(new Setting<>("Заходить в настоящие", true));
        settings.add(new Setting<>("АвтоСелл", true));
        settings.add(new Setting<>("Задержка автоселла", (Number) 120000));
        settings.add(new Setting<>("Задержка /ah", (Number) 5000));
        settings.add(new Setting<>("Поиск", ""));
//        settings.add(new Setting<>("Менять название предметов", false));
//        settings.add(new Setting<>("Название предмета", ""));
    }

    public static Setting<?> getSetting(String name) {
        return settings.stream()
                .filter(setting -> setting.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }
}
