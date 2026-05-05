package ru.nedan.neverbuy.autobuy.plugins.impl;

import com.google.gson.JsonObject;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Hand;
import ru.nedan.neverapi.async.AsyncRunManager;
import ru.nedan.neverapi.event.impl.EventMessage;
import ru.nedan.neverapi.event.impl.EventWindowOpen;
import ru.nedan.neverapi.math.TimerUtility;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.Utils;
import ru.nedan.neverbuy.autobuy.AutoBuy;
import ru.nedan.neverbuy.autobuy.plugins.api.AutoBuyProcess;
import ru.nedan.neverbuy.autobuy.plugins.api.Plugin;
import ru.nedan.neverbuy.config1.GlobalConfig;
import ru.nedan.neverbuy.event.EventLine;
import ru.nedan.neverbuy.items.CollectItem;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Random;

public class AutoSellPlugin extends Plugin {

    private final Random random = new Random();
    private long nextRandom;

    @Override
    public void onTick(AutoBuyProcess process) {
        AutoBuy autoBuy = process.getAutoBuy();
        Map<String, Boolean> flags = autoBuy.getFlags();
        Map<String, TimerUtility> timers = autoBuy.getTimersMap();

        if (!flags.get("autosell.enabled")) {
            if (GlobalConfig.getSetting("АвтоСелл").getValueAs(Boolean.class)) {
                if (timers.get("autosell.enable").hasPasses(GlobalConfig.getSetting("Задержка автоселла").getValueAs(Number.class).longValue())) {
                    timers.get("autosell.enable").updateLast();
                    flags.replace("resell.enabled", true);
                    return;
                }
            }

            if (mc.currentScreen instanceof GenericContainerScreen) {
                GenericContainerScreen screen = (GenericContainerScreen) mc.currentScreen;
                GenericContainerScreenHandler screenHandler = screen.getScreenHandler();

                String title = ChatUtil.stripTextFormat(screen.getTitle().getString());

                if (flags.get("resell.enabled")) {
                    if (timers.get("resell.allow").hasPasses(600)) {
                        timers.get("resell.allow").updateLast();
                        if (!title.contains("Хранилище"))
                            AutoBuy.clickSlot(screenHandler.syncId, 46, 0, SlotActionType.PICKUP, true);
                        else {
                            if (screenHandler.slots.get(0).getStack().isEmpty()) {
                                autoBuy.closePage();

                                AsyncRunManager.await(EventWindowOpen.class, ev1 -> ev1.getScreen() == null).thenRun(() -> {
                                    flags.replace("autosell.enabled", true);
                                });

                                flags.replace("resell.enabled", false);
                            } else {
                                AutoBuy.clickSlot(screenHandler.syncId, 0, 0, SlotActionType.PICKUP, false);
                            }
                        }
                    }

                    return;
                }
            }

            if (timers.get("autosell.open").hasPasses(GlobalConfig.getSetting("Задержка /ah").getValueAs(Number.class).longValue())) {
                timers.get("autosell.open").updateLast();
                String settingValue = GlobalConfig.getSetting("Поиск").getValueAs(String.class);
                String search = !settingValue.isEmpty() ? " search " + settingValue : "";

                String message = "/ah" + search;

                if (!(mc.currentScreen instanceof GenericContainerScreen)) {
                    mc.player.sendChatMessage(message);

                    flags.replace("ab.allowNext", false);

                    AsyncRunManager.await(EventWindowOpen.class, event -> event.getScreen() instanceof GenericContainerScreen);
                }

                JsonObject object = new JsonObject();
                object.addProperty("action", "checkCondition");
                object.addProperty("what", "currentScreen");

                NeverBuy.getInstance().getClient().sendMessage(object.toString());
                AsyncRunManager.await(EventLine.class, event -> event.isClient() && event.getLine().contains("EXISTS")).thenAccept(event -> {
                    String n = event.getLine();

                    if (n.equalsIgnoreCase("NOTEXISTS")) {
                        flags.replace("ab.allowNext", false);
                        JsonObject object1 = new JsonObject();
                        object1.addProperty("action", "chat");
                        object1.addProperty("message", message);
                        NeverBuy.getInstance().getClient().sendMessage(object1.toString());
                        AsyncRunManager.await(EventLine.class, event1 -> event1.isClient() && event1.getLine().startsWith("WINDOWOPENED")).thenAccept(ev -> flags.replace("ab.allowNext", true));
                    } else {
                        flags.replace("ab.allowNext", true);
                    }
                });
            }

            return;
        }

        if (mc.player.inventory.main.stream().noneMatch(item -> autoBuy.getItem(item) != null)) {
            flags.replace("autosell.enabled", false);
            return;
        }

        process.setCanceled(true);

        for (int i = 0; i < 9; i++) {
            if (timers.get("autosell.sell").hasPasses(200 + nextRandom)) {
                ItemStack stack = mc.player.inventory.getStack(i);
                boolean isPhantom = !Utils.getSeller(stack).equals("a");

                if (stack.isEmpty() || isPhantom) continue;

                CollectItem abItem = autoBuy.getItem(stack);

                if (abItem == null) continue;
                timers.get("autosell.sell").updateLast();

                BigDecimal priceByOne = autoBuy.getPriceMap().getPrice(abItem).getRight();
                BigDecimal price = new BigDecimal(priceByOne.intValue() * stack.getCount());
                price = roundToSell(price);

                if (i < 9) {
                    if (mc.player.inventory.selectedSlot != i) {
                        mc.player.inventory.selectedSlot = i;
                        mc.player.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(i));
                        return;
                    }

                    mc.player.sendChatMessage("/ah sell " + price);
                } else {
                    mc.interactionManager.pickFromInventory(i);
                    mc.player.sendChatMessage("/ah sell " + price);
                    mc.player.swingHand(Hand.MAIN_HAND);
                }

                nextRandom = random.nextInt(1001);

                AsyncRunManager.await(EventMessage.class, event ->
                        !event.isSend() && (event.getMessage().matches(".*\\[☃\\] Предмет .+ выставлен на продажу!.*") || event.getMessage().contains("[☃] Освободите хранилище или уберите предметы с продажи"))
                ).thenAccept(event -> {
                    if (event.getMessage().contains("Освободите хранилище или уберите предметы с продажи")) {
                        flags.replace("autosell.enabled", false);
                    }

                    timers.get("autosell.sell").updateLast();
                });
            }
        }
    }

    public static BigDecimal roundToSell(BigDecimal bd) {
        BigDecimal currentVal = bd.setScale(0, RoundingMode.UP);
        long value = currentVal.longValue();

        if (value < 999) {
            return BigDecimal.valueOf(999);
        }

        long lastThreeDigits = value % 1000;

        if (lastThreeDigits == 999) {
            return currentVal;
        } else {
            BigDecimal baseValue = currentVal.divideToIntegralValue(BigDecimal.valueOf(1000))
                    .multiply(BigDecimal.valueOf(1000));

            BigDecimal candidate = baseValue.add(BigDecimal.valueOf(999));

            if (candidate.compareTo(currentVal) < 0) {
                return baseValue.add(BigDecimal.valueOf(1000)).add(BigDecimal.valueOf(999));
            } else {
                return candidate;
            }
        }
    }

/*    public static void main(String[] args) {
        BigDecimal bd = new BigDecimal("39374674764");
        System.out.println(roundToSell(bd));
    }*/

}
