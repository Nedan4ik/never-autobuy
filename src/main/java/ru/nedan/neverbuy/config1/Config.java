package ru.nedan.neverbuy.config1;

import lombok.Getter;
import ru.nedan.neverbuy.config.Setting;

import java.util.ArrayList;
import java.util.List;

public abstract class Config {

    @Getter
    private static final List<Setting<?>> settings = new ArrayList<>();

    public abstract void readFromFile(String fileName);
    public abstract void saveInConfig(String fileName);

    public abstract String defaultName();

}
