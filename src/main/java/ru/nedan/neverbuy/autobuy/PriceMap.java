package ru.nedan.neverbuy.autobuy;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import ru.nedan.neverbuy.utils.Pair;
import ru.nedan.neverbuy.items.CollectItem;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

public class PriceMap {

    private final Map<CollectItem, Pair<BigDecimal, BigDecimal>> prices = new HashMap<>();

    public void putPrice(CollectItem collectItem, BigDecimal buyPrice, BigDecimal sellPrice) {
        prices.put(collectItem, new Pair<>(buyPrice, sellPrice));
    }

    public void putPrice(String name, BigDecimal buyPrice, BigDecimal sellPrice) {
        prices.keySet().stream()
                .filter(item -> item.getName().equalsIgnoreCase(name))
                .findFirst()
                .ifPresent(collectItem -> prices.put(collectItem, new Pair<>(buyPrice, sellPrice)));
    }

    public Map<CollectItem, Pair<BigDecimal, BigDecimal>> allPrices() {
        return prices;
    }

    public Pair<BigDecimal, BigDecimal> getPrice(CollectItem item) {
        return prices.get(item);
    }
}