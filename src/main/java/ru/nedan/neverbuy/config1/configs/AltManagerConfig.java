package ru.nedan.neverbuy.config1.configs;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.nedan.neverbuy.config1.Config;

import java.util.ArrayList;
import java.util.List;

@Getter
public class AltManagerConfig extends Config {
    private final List<String> altAccounts = new ArrayList<>();
    private final List<String> fastJoinServers = new ArrayList<>();

    @Override
    public void readFromFile(String fileName) {
        String fullPath = "./config/" + fileName + ".alts";
        JsonElement data = ru.nedan.neverapi.etc.Config.readData(fullPath);

        if (data == null || !data.isJsonObject()) return;

        JsonObject object = data.getAsJsonObject();

        this.altAccounts.clear();
        this.fastJoinServers.clear();

        JsonArray accounts = object.getAsJsonArray("accounts");
        if (accounts != null) {
            for (JsonElement element : accounts) {
                this.altAccounts.add(element.getAsString());
            }
        }

        JsonArray servers = object.getAsJsonArray("fastJoinServers");
        if (servers != null) {
            for (JsonElement element : servers) {
                this.fastJoinServers.add(element.getAsString());
            }
        }
    }

    @Override
    public void saveInConfig(String fileName) {
        String fullPath = "./config/" + fileName + ".alts";
        JsonObject main = new JsonObject();
        JsonArray accounts = new JsonArray();
        JsonArray fastJoinServers = new JsonArray();

        this.altAccounts.forEach(accounts::add);
        this.fastJoinServers.forEach(fastJoinServers::add);

        main.add("accounts", accounts);
        main.add("fastJoinServers", fastJoinServers);

        ru.nedan.neverapi.etc.Config.saveData(fullPath, main);
    }

    @Override
    public String defaultName() {
        return "altmanager";
    }
}
