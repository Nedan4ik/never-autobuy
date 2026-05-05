package ru.nedan.neverbuy.autobuy.plugins.api;

import lombok.Getter;
import lombok.Setter;
import ru.nedan.neverbuy.autobuy.AutoBuy;

@Getter
@Setter
public class AutoBuyProcess {
    private final AutoBuy autoBuy;
    private boolean canceled;

    public AutoBuyProcess(AutoBuy autoBuy) {
        this.autoBuy = autoBuy;
    }
}
