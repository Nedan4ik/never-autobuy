package ru.nedan.neverbuy.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class Setting<Val> {
    private final String name;
    private Val value, defaultValue;

    public Setting(String name, Val value) {
        this.name = name;
        this.value = value;
        this.defaultValue = value;
    }

    @SuppressWarnings("unchecked")
    public void setValue(Object object) {
        this.value = (Val) object;
    }

/*    @SuppressWarnings("unchecked")
    public void setValueString(String string) {
        this.value = (Val) string;
    }


    public void setValueBoolean(boolean aBoolean) {
        this.value = (Val) aBoolean;
    }

    @SuppressWarnings("unchecked")
    public void setValueNumber(BigDecimal bigDecimal) {
        this.value = (Val) bigDecimal;
    }*/

    @SuppressWarnings("unchecked")
    public void parse(JsonObject fullObject) {
        JsonElement element = fullObject.get(this.name);

        if (element == null || element.isJsonNull()) return;

        JsonObject object = element.getAsJsonObject();

        if (value instanceof Number)
            value = (Val) object.get("value").getAsBigDecimal();
        else if (value instanceof Boolean)
            value = (Val) (Boolean) object.get("value").getAsBoolean();
        else if (value instanceof String)
            value = (Val) object.get("value").getAsString();
    }

    public <T> T getValueAs(Class<T> clazz) {
        if (clazz.isInstance(value)) {
            return clazz.cast(value);
        }
        return null;
    }
}
