package ru.nedan.neverbuy.config1.configs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.config.Setting;
import ru.nedan.neverbuy.config1.Config;
import ru.nedan.neverbuy.config1.GlobalConfig;
import ru.nedan.neverbuy.items.CollectItem;
import ru.nedan.neverbuy.utils.Pair;

import java.math.BigDecimal;

public class PricesConfig extends Config {

    public void read(JsonObject object) {
        for (CollectItem collectItem : NeverBuy.getInstance().getAutoBuy().getItems()) {
            String name = collectItem.getName();

            JsonElement itemElement = object.get(name);

            if (itemElement == null || itemElement.isJsonNull()) continue;

            JsonObject itemObject = itemElement.getAsJsonObject();
            BigDecimal buyPrice = itemObject.get("buyPrice").getAsBigDecimal();
            BigDecimal sellPrice = itemObject.get("sellPrice").getAsBigDecimal();

            NeverBuy.getInstance().getAutoBuy().getPriceMap().putPrice(collectItem, buyPrice, sellPrice);
        }

        JsonObject settingsObject = object.getAsJsonObject("settings");

        for (Setting<?> setting : GlobalConfig.getSettings())
            setting.parse(settingsObject);
    }

    @Override
    public void readFromFile(String fileName) {
        String fullPath = "./config/" + fileName + ".prices";
        JsonElement data = ru.nedan.neverapi.etc.Config.readData(fullPath);

        if (data == null) return;

        read(data.getAsJsonObject());
    }

    @Override
    public void saveInConfig(String fileName) {
        String fullPath = "./config/" + fileName + ".prices";
        JsonObject main = new JsonObject();

        for (CollectItem collectItem : NeverBuy.getInstance().getAutoBuy().getItems()) {
            Pair<BigDecimal, BigDecimal> prices = NeverBuy.getInstance().getAutoBuy().getPriceMap().getPrice(collectItem);

            if (prices == null) continue;

            JsonObject itemObject = new JsonObject();
            itemObject.addProperty("buyPrice", prices.getLeft());
            itemObject.addProperty("sellPrice", prices.getRight());

            main.add(collectItem.getName(), itemObject);
        }

        JsonObject settings = new JsonObject();

        for (Setting<?> setting : GlobalConfig.getSettings()) {
            JsonObject valueObject = new JsonObject();
            Object value = setting.getValue();

            if (value instanceof Number) {
                valueObject.addProperty("value", (Number) value);
            } else if (value instanceof Boolean) {
                valueObject.addProperty("value", (Boolean) value);
            } else if (value instanceof String) {
                valueObject.addProperty("value", (String) value);
            } else {
                valueObject.addProperty("value", value.toString());
            }

            settings.add(setting.getName(), valueObject);
        }

        main.add("settings", settings);
        ru.nedan.neverapi.etc.Config.saveData(fullPath, main);
    }

    @Override
    public String defaultName() {
        return "prices";
    }
}
