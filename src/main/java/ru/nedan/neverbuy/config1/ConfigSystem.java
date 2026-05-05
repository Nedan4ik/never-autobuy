package ru.nedan.neverbuy.config1;

import lombok.NonNull;
import ru.nedan.neverbuy.config1.configs.AltManagerConfig;
import ru.nedan.neverbuy.config1.configs.PricesConfig;

import java.util.ArrayList;
import java.util.List;

public class ConfigSystem {
    private static final List<Config> system = new ArrayList<>();

    static {
        registerInSystem(new AltManagerConfig());
        registerInSystem(new PricesConfig());
    }

    private static void registerInSystem(@NonNull Config config) {
        system.add(config);
    }

    public static void saveConfigs() {
        system.forEach(config -> config.saveInConfig(config.defaultName()));
    }

    @SuppressWarnings("unchecked")
    public static <T extends Config> T getConfig(Class<? extends T> clazz) {
        return (T) system.stream()
                .filter(config -> config.getClass() == clazz)
                .findFirst()
                .orElse(null);
    }

    public static void readConfigs() {
        system.forEach(config -> config.readFromFile(config.defaultName()));
    }
}
