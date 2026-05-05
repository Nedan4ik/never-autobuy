package ru.nedan.neverbuy.autobuy.plugins.impl;

import com.google.gson.JsonObject;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import ru.nedan.neverapi.async.AsyncRunManager;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.TextBuilder;
import ru.nedan.neverapi.event.impl.EventMessage;
import ru.nedan.neverapi.event.impl.EventPress;
import ru.nedan.neverapi.event.impl.EventWindowOpen;
import ru.nedan.neverapi.math.TimerUtility;
import ru.nedan.neverbuy.Utils;
import ru.nedan.neverbuy.autobuy.AutoBuy;
import ru.nedan.neverbuy.autobuy.PriceMap;
import ru.nedan.neverbuy.autobuy.plugins.api.AutoBuyProcess;
import ru.nedan.neverbuy.autobuy.plugins.api.Plugin;
import ru.nedan.neverbuy.items.CollectItem;
import ru.nedan.neverbuy.utils.GenericContainerScreenHook;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AutoSetupPlugin extends Plugin {

    private final TimerUtility startItem = new TimerUtility();
    private boolean enabled;

    public AutoSetupPlugin() {
        EventPress.addListener(EventPress.class, e -> {
            if (e.getAction() == 1) {
                if (e.getKey() == GLFW.GLFW_KEY_NUM_LOCK) {
                    enabled = !enabled;
                    locked = false;

                    Text text = new TextBuilder()
                            .append("АвтоСетап успешно ")
                            .append(enabled ? "включен!" : "выключен!", enabled ? Formatting.GREEN : Formatting.RED)
                            .build();

                    ChatUtility.sendMessage(text);

                    if (enabled) {
                        asAdded.clear();
                    }
                }
            }
        });
    }

    private final List<CollectItem> asAdded = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private boolean locked = false;

    @Override
    public void onTick(AutoBuyProcess process) {
        if (!enabled) return;

        process.setCanceled(true);

        if (locked) return;

        AutoBuy autoBuy = process.getAutoBuy();

        CollectItem abItem = autoBuy.getItems().stream()
                .filter(abItem1 -> !asAdded.contains(abItem1))
                .findFirst()
                .orElse(null);

        if (abItem == null) {
            enabled = false;
            return;
        }

        locked = true;
        mc.player.sendChatMessage("/ah search " + abItem.getName().substring(0, abItem.getName().length() - 1));

        AsyncRunManager.await(EventMessage.class, eventMessage -> !eventMessage.isSend()).thenAccept(eventMessage -> {
            if (eventMessage.getMessage().contains("Такого предмета не существует")) {
                asAdded.add(abItem);
                setLocked();
            } else if (eventMessage.getMessage().contains("После входа на режим необходимо немного подождать перед использованием аукциона.")){
                setLocked();
            }
        });

        AsyncRunManager.await(EventWindowOpen.class, event -> event.getScreen() instanceof GenericContainerScreen).thenAccept(e -> {
            AsyncRunManager.waitForTicks(15).thenRun(() -> {
                GenericContainerScreen screen = (GenericContainerScreen) e.getScreen();

                Slot slot = screen.getScreenHandler().slots.stream()
                        .filter(slot1 -> Utils.getPrice(slot1.getStack()) != -1)
//                        .filter(slot1 -> autoBuy.getItem(slot1.getStack()) == abItem)
                        .min(Comparator.comparingInt(slo1t -> Utils.getPrice(slo1t.getStack())))
                        .orElse(null);

                System.out.println(slot);

                if (slot == null) {
                    asAdded.add(abItem);
//                    abItem.setInAutoSetup(true);
                } else {
                    ChatUtility.sendMessage(abItem.getName() + ": ");

                    int originalPrice = Utils.getPrice(slot.getStack()) / slot.getStack().getCount();

                    int discountedBuyPrice = (int) Math.ceil(originalPrice * 0.8);
                    int increasedSellPrice = (int) Math.ceil(originalPrice * 0.9);

                    ChatUtility.sendMessage("Оригинальная цена: " + originalPrice);
                    ChatUtility.sendMessage("Цена покупки: " + discountedBuyPrice);
                    ChatUtility.sendMessage("Цена продажи: " + increasedSellPrice);

                    autoBuy.getPriceMap().putPrice(abItem, new BigDecimal(discountedBuyPrice), new BigDecimal(increasedSellPrice));
                    asAdded.add(abItem);
                }

                mc.player.closeHandledScreen();

                setLocked();
            });
        });
    }

    private void setLocked() {
        AsyncRunManager.waitForTicks(2).thenRun(() -> {
            locked = false;
        });
    }

}
