package ru.nedan.neverbuy.autobuy;

import com.google.gson.JsonObject;
import lombok.Getter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Formatting;
import net.minecraft.util.registry.Registry;
import ru.nedan.neverapi.async.AsyncRunManager;
import ru.nedan.neverapi.etc.ChatUtility;
import ru.nedan.neverapi.etc.TextBuilder;
import ru.nedan.neverapi.event.api.Event;
import ru.nedan.neverapi.event.impl.EventMessage;
import ru.nedan.neverapi.event.impl.EventPlayerTick;
import ru.nedan.neverapi.event.impl.EventWindowOpen;
import ru.nedan.neverapi.math.TimerUtility;
import ru.nedan.neverbuy.NeverBuy;
import ru.nedan.neverbuy.Utils;
import ru.nedan.neverbuy.autobuy.plugins.api.AutoBuyProcess;
import ru.nedan.neverbuy.autobuy.plugins.api.Plugin;
import ru.nedan.neverbuy.autobuy.plugins.impl.AutoSellPlugin;
import ru.nedan.neverbuy.autobuy.plugins.impl.AutoSetupPlugin;
import ru.nedan.neverbuy.config1.GlobalConfig;
import ru.nedan.neverbuy.event.EventLine;
import ru.nedan.neverbuy.items.CollectItem;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

@Getter
public class AutoBuy {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private final List<CollectItem> items = new ArrayList<>();
    private final PriceMap priceMap = new PriceMap();

    final Map<String, TimerUtility> timersMap = new HashMap<>();
    public final Map<String, Boolean> flags = new HashMap<>();

    final Set<Integer> slotSet = new HashSet<>(), activeToBuySet = new HashSet<>();
    private Slot updateSlot;

    ItemStack activeStack = ItemStack.EMPTY;
    private final List<Plugin> plugins = new ArrayList<>();

    private final Random random = new Random();
    private long nextRandom;

    public BigDecimal balance = BigDecimal.ZERO;

    public AutoBuy() {
//        addItems();
        putTimers();

        flags.put("ab.allowNext", true);
        flags.put("autosell.enabled", false);
        flags.put("resell.enabled", false);

        plugins.add(new AutoSetupPlugin());
        plugins.add(new AutoSellPlugin());

        Event.addListener(EventPlayerTick.class, e -> {
            if (!NeverBuy.getInstance().isState()) return;
            if (NeverBuy.getInstance().getServer().isServerOpened()) {
                if (timersMap.get("warn").hasPasses(10000)) {
                    timersMap.get("warn").updateLast();
                    Text text = new TextBuilder()
                            .append("АвтоБай ")
                            .append("не работает!", Formatting.RED)
                            .append(" Эта сессия работает как сервер! Подключитесь к нему с другой сессии чтобы автобай работал там.")
                            .build();

                    ChatUtility.sendMessage(text);
                }
                return;
            } else if (!NeverBuy.getInstance().getClient().isOpened()) {
                if (timersMap.get("warn").hasPasses(10000)) {
                    timersMap.get("warn").updateLast();
                    Text text = new TextBuilder()
                            .append("АвтоБай ")
                            .append("не работает!", Formatting.RED)
                            .append(" Подключитесь к серверу чтобы он начал работать.")
                            .build();

                    ChatUtility.sendMessage(text);
                }

                return;
            }

            AutoBuyProcess process = new AutoBuyProcess(this);

            for (Plugin plugin : plugins) {
                plugin.onTick(process);

                if (process.isCanceled()) return;
            }

            if (process.isCanceled()) return;

            if (!flags.get("ab.allowNext")) return;

            if (mc.currentScreen instanceof GenericContainerScreen) {
                GenericContainerScreen screen = (GenericContainerScreen) mc.currentScreen;
                GenericContainerScreenHandler screenHandler = screen.getScreenHandler();

                String title = ChatUtil.stripTextFormat(screen.getTitle().getString());
                if (title.contains("Подтверждение покупки") || title.contains("Подозрительная цена")) {
                    clickSlot(screenHandler.syncId, 0, 0, SlotActionType.PICKUP, false);
                    flags.replace("ab.allowNext", false);

                    AsyncRunManager.await(EventWindowOpen.class, event -> event.getScreen() instanceof GenericContainerScreen).thenRun(() -> {
                        flags.replace("ab.allowNext", true);
                    });

                    return;
                }

                if (flags.get("resell.enabled")) {
                    if (timersMap.get("resell.allow").hasPasses(1000)) {
                        timersMap.get("resell.allow").updateLast();
                        if (!title.contains("Хранилище"))
                            clickSlot(screenHandler.syncId, 46, 0, SlotActionType.PICKUP, true);
                        else {
                            if (screenHandler.slots.get(0).getStack().isEmpty()) {
                                closePage();

                                AsyncRunManager.await(EventWindowOpen.class, ev1 -> ev1.getScreen() == null).thenRun(() -> {
                                    flags.replace("autosell.toggled", true);
                                });

                                flags.replace("resell.toggled", false);
                            } else {
                                clickSlot(screenHandler.syncId, 0, 0, SlotActionType.PICKUP, false);
                            }
                        }
                    }

                    return;
                }

                if (timersMap.get("ab.antiafk").hasPasses(30000)) {
                    timersMap.get("ab.antiafk").updateLast();
                    mc.player.jump();
                    JsonObject jsonObject = new JsonObject();
                    jsonObject.addProperty("action", "antiAfk");
                    NeverBuy.getInstance().getClient().sendMessage(jsonObject.toString());
                }

                List<Slot> slots = new ArrayList<>(screenHandler.slots);
                if (timersMap.get("update").hasPasses(GlobalConfig.getSetting("Задержка обновления").getValueAs(Number.class).longValue() + nextRandom) && updateSlot != slots.get(49)) {
                    clickSlot(screenHandler.syncId, 49, 0, SlotActionType.THROW, true);
                    timersMap.get("update").updateLast();
                    updateSlot = slots.get(49);
                    slotSet.clear();
                    activeToBuySet.clear();

                    JsonObject object = new JsonObject();
                    object.addProperty("action", "windowClick");
                    object.addProperty("slot", 49);
                    object.addProperty("button", 0);
                    object.addProperty("slotActionType", SlotActionType.PICKUP.name());
                    object.addProperty("silent", true);

                    NeverBuy.getInstance().getClient().sendMessage(object.toString());
                    nextRandom = 50 + random.nextInt(301);
                }

                for (Slot slot : slots) {
//                    if (slotSet.contains(slot.id) && !activeToBuySet.contains(slot.id)) continue;
//                    slotSet.add(slot.id);

                    ItemStack stack = slot.getStack();

                    if (stack.isEmpty() || Utils.getPrice(stack) == -1) continue;

                    if (timersMap.get("buy").hasPasses(600)) {
                        isValid(slot).thenAccept(valid -> {
                            if (valid) {
                                activeStack = slot.getStack().copy();
                                clickSlot(screenHandler.syncId, slot.id, 0, SlotActionType.QUICK_MOVE, false);
                                activeToBuySet.add(slot.id);
                                timersMap.get("buy").updateLast();
                            }
                        });
                    }
                }
            }
        });

        Event.addListener(EventMessage.class, e -> {
            if (e.isSend()) {
                if (e.getMessage().startsWith("/ah") && !e.getMessage().contains("search") && !e.getMessage().contains("sell")) {
                    AsyncRunManager.await(EventWindowOpen.class, event -> event.getScreen() instanceof GenericContainerScreen).thenAccept(ev -> {
                        if (GlobalConfig.getSetting("Заходить в настоящие").getValueAs(Boolean.class)) {
                            GenericContainerScreen genericContainerScreen = (GenericContainerScreen) ev.getScreen();
                            flags.replace("ab.allowNext", false);

                            AsyncRunManager.waitForTicks(30).thenRun(() -> {
                                if (mc.currentScreen != genericContainerScreen) return;

                                AutoBuy.clickSlot(genericContainerScreen.getScreenHandler().syncId, 52, 0, SlotActionType.PICKUP, false);

                                AsyncRunManager.waitForTicks(20).thenRun(() -> {
                                    if (mc.currentScreen instanceof GenericContainerScreen && ChatUtil.stripTextFormat(mc.currentScreen.getTitle().getString()).contains("Выбор категории")) {
                                        GenericContainerScreen genericContainerScreen1 = (GenericContainerScreen) mc.currentScreen;
                                        AutoBuy.clickSlot(genericContainerScreen1.getScreenHandler().syncId, 31, 0, SlotActionType.PICKUP, false);
                                        flags.replace("ab.allowNext", true);
                                    }
                                });
                            });
                        } else {
                            flags.replace("ab.allowNext", true);
                        }
                    });
                }
            }
        });
    }

    boolean forward = true;

    public void closePage() {
        AtomicBoolean atomicBoolean = new AtomicBoolean(false);

        mc.openScreen(null);

//        if (forward) {
//            mc.options.keyForward.setPressed(true);
//        } else {
//            mc.options.keyBack.setPressed(true);
//        }

        AsyncRunManager.once(EventWindowOpen.class, eventWindowOpen -> {
            atomicBoolean.set(true);

            AsyncRunManager.waitForTicks(0).thenRun(() -> {
                if (forward) {
                    mc.options.keyForward.setPressed(true);

                    AsyncRunManager.waitForTicks(5).thenRun(() -> {
                        mc.options.keyForward.setPressed(false);
                    });
                } else {
                    mc.options.keyBack.setPressed(true);

                    AsyncRunManager.waitForTicks(5).thenRun(() -> {
                        mc.options.keyBack.setPressed(false);
                    });
                }
                forward = !forward;
            });
        }, eventWindowOpen -> eventWindowOpen.getScreen() == null);

        AsyncRunManager.waitForTicks(30)
                .thenRun(() -> {
                    if (!atomicBoolean.get()) {
                        System.out.println("Не удалось закрыть страницу аукциона. Повторяю попытку.");
                        closePage();
                    }
                });
    }

    private CompletableFuture<Boolean> isValid(Slot slot) {
        ItemStack stack = slot.getStack();
        CollectItem collectItem = getItem(stack);

        if (collectItem == null) return CompletableFuture.completedFuture(false);

        String seller = Utils.getSeller(stack);
        int price = Utils.getPrice(stack);

        if (balance.longValue() < price) return CompletableFuture.completedFuture(false);

        BigDecimal buyPrice = priceMap.getPrice(collectItem).getLeft();

        if (buyPrice.floatValue() * stack.getCount() < price)
            return CompletableFuture.completedFuture(false);

        JsonObject jsonObject = new JsonObject();

        jsonObject.addProperty("action", "check");
        jsonObject.addProperty("seller", seller);
        jsonObject.addProperty("price", price);
        jsonObject.addProperty("count", stack.getCount());
        jsonObject.addProperty("name", Registry.ITEM.getId(stack.getItem()).toString().replace("minecraft:", ""));
        jsonObject.addProperty("slotId", slot.id);

        NeverBuy.getInstance().getClient().sendMessage(jsonObject.toString());

        return AsyncRunManager.await(EventLine.class, event -> event.isClient() && event.getLine().startsWith("CHECKED|"))
                .thenApplyAsync(event -> {
                    String[] split = event.getLine().split("\\|");
                    boolean bool = Boolean.parseBoolean(split[1]);
                    int slotId = Integer.parseInt(split[2]);

                    return bool && slotId == slot.id;
                });
    }

    public CollectItem getItem(ItemStack stack) {
        return items.stream()
                .filter(item -> CollectItem.CHECKER.test(stack, item))
                .findFirst()
                .orElse(null);
    }

    public static ItemStack clickSlot(int syncId, int slot, int mouseButton, SlotActionType actionType, boolean silent) {
        if (silent) {
            ItemStack stack = ((GenericContainerScreen) mc.currentScreen).getScreenHandler().slots.get(slot).getStack();
            short s = mc.player.currentScreenHandler.getNextActionId(mc.player.inventory);
            mc.player.networkHandler.sendPacket(new ClickSlotC2SPacket(syncId, slot, mouseButton, actionType, stack, s));
            return stack;
        } else {
            return mc.interactionManager.clickSlot(syncId, slot, mouseButton, actionType, mc.player);
        }
    }

    private void putTimers() {
        timersMap.put("update", new TimerUtility());
        timersMap.put("ab.antiafk", new TimerUtility());

        timersMap.put("buy", new TimerUtility());
        timersMap.put("warn", new TimerUtility());

        timersMap.put("autosell.sell", new TimerUtility());
        timersMap.put("autosell.open", new TimerUtility());
        timersMap.put("autosell.enable", new TimerUtility());

        timersMap.put("resell.allow", new TimerUtility());
    }

/*    public void readItems(JsonObject object) {
        items.clear();
        priceMap.allPrices().clear();

        for (Map.Entry<String, JsonElement> elementEntry : object.entrySet()) {
            String name = elementEntry.getKey();
            JsonObject itemObject = elementEntry.getValue().getAsJsonObject();

            String stackNbt = itemObject.get("stackNbt").getAsString();
            BigDecimal buyPrice = itemObject.has("buyPrice") ? itemObject.get("buyPrice").getAsBigDecimal() : BigDecimal.ZERO;
            BigDecimal sellPrice = itemObject.has("sellPrice") ? itemObject.get("sellPrice").getAsBigDecimal() : BigDecimal.ZERO;

            ItemStack stack = deserialize(stackNbt);

            CollectItem collectItem = new CollectItem()
                    .setStack(stack)
                    .setName(name);

            if (itemObject.has("tag")) {
                collectItem.setTag(itemObject.get("tag").getAsString());
            }

            if (itemObject.has("attributes")) {
                JsonArray attrArray = itemObject.getAsJsonArray("attributes");
                for (JsonElement attrElem : attrArray) {
                    JsonObject attrObj = attrElem.getAsJsonObject();

                    String attrKey = attrObj.get("attributeKey").getAsString();
                    double value = attrObj.get("value").getAsDouble();
                    String operationStr = attrObj.get("operation").getAsString();

                    EntityAttribute attribute = findAttributeByKey(attrKey);
                    EntityAttributeModifier.Operation operation = EntityAttributeModifier.Operation.valueOf(operationStr);

                    if (attribute != null) {
                        AttributeData attrData = new AttributeData(attribute, value, operation);
                        collectItem.addAttributes(attrData);
                    }
                }
            }

            if (itemObject.has("enchantments")) {
                JsonArray enchArray = itemObject.getAsJsonArray("enchantments");
                for (JsonElement enchElem : enchArray) {
                    JsonObject enchObj = enchElem.getAsJsonObject();

                    String enchKey = enchObj.get("enchantmentKey").getAsString();
                    int level = enchObj.get("level").getAsInt();

                    Enchantment enchantment = findEnchantmentByKey(enchKey);
                    if (enchantment != null) {
                        EnchantmentData enchData = new EnchantmentData(enchantment, level);
                        collectItem.addEnchantments(enchData);
                    }
                }
            }

            if (itemObject.has("effects")) {
                JsonArray effectsArray = itemObject.getAsJsonArray("effects");
                for (JsonElement effectElem : effectsArray) {
                    JsonObject effectObj = effectElem.getAsJsonObject();

                    String effectKey = effectObj.get("effectKey").getAsString();
                    int amplifier = effectObj.get("amplifier").getAsInt();
                    int duration = effectObj.get("duration").getAsInt();

                    StatusEffect effectType = findStatusEffectByKey(effectKey);
                    if (effectType != null) {
                        EffectData effectData = new EffectData(effectType, amplifier, duration);
                        collectItem.addEffects(effectData);
                    }
                }
            }

            if (itemObject.has("tooltip")) {
                JsonArray tooltipArray = itemObject.getAsJsonArray("tooltip");
                List<String> tooltips = new ArrayList<>();
                for (JsonElement lineElem : tooltipArray) {
                    tooltips.add(lineElem.getAsString());
                }
                collectItem.addTooltips(tooltips.toArray(new String[0]));
            }

            priceMap.putPrice(collectItem, buyPrice, sellPrice);
            items.add(collectItem);
        }
    }*/

/*    public String saveItems() {
        JsonObject itemsObject = new JsonObject();
        JsonObject object = new JsonObject();

        for (CollectItem collectItem : items) {
            JsonObject itemObject = new JsonObject();

            String serializedStack = serialize(collectItem.getStack());
            itemObject.addProperty("stackNbt", serializedStack);

//            Pair<BigDecimal, BigDecimal> price = priceMap.getPrice(collectItem);
//            itemObject.addProperty("buyPrice", price.getLeft());
//            itemObject.addProperty("sellPrice", price.getRight());

            if (collectItem.getTag() != null) {
                itemObject.addProperty("tag", collectItem.getTag());
            }

            if (!collectItem.getAttributesData().isEmpty()) {
                JsonArray attrArray = new JsonArray();
                for (AttributeData attr : collectItem.getAttributesData()) {
                    JsonObject attrObj = new JsonObject();
                    attrObj.addProperty("attributeKey", attr.getAttribute().getTranslationKey());
                    attrObj.addProperty("value", attr.getValue());
                    attrObj.addProperty("operation", attr.getType().toString());
                    attrArray.add(attrObj);
                }
                itemObject.add("attributes", attrArray);
            }

            if (!collectItem.getEnchantmentsData().isEmpty()) {
                JsonArray enchArray = new JsonArray();
                for (EnchantmentData ench : collectItem.getEnchantmentsData()) {
                    JsonObject enchObj = new JsonObject();
                    enchObj.addProperty("enchantmentKey", ench.getEnchantment().getTranslationKey());
                    enchObj.addProperty("level", ench.getLevel());
                    enchArray.add(enchObj);
                }
                itemObject.add("enchantments", enchArray);
            }

            if (!collectItem.getEffects().isEmpty()) {
                JsonArray effectsArray = new JsonArray();
                for (EffectData effect : collectItem.getEffects()) {
                    JsonObject effectObj = new JsonObject();
                    effectObj.addProperty("effectKey", effect.getEffectType().getName().getString());
                    effectObj.addProperty("amplifier", effect.getAmplifier());
                    effectObj.addProperty("duration", effect.getDuration());
                    effectsArray.add(effectObj);
                }
                itemObject.add("effects", effectsArray);
            }

            if (!collectItem.getTooltip().isEmpty()) {
                JsonArray tooltipArray = new JsonArray();
                for (String line : collectItem.getTooltip()) {
                    tooltipArray.add(line);
                }
                itemObject.add("tooltip", tooltipArray);
            }

            object.add(collectItem.getName(), itemObject);
        }

        itemsObject.add("items", object);
        return itemsObject.toString();
    }*/

    private static EntityAttribute findAttributeByKey(String key) {
        return Registry.ATTRIBUTE.stream()
                .filter(attr -> attr.getTranslationKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    private static Enchantment findEnchantmentByKey(String key) {
        return Registry.ENCHANTMENT.stream()
                .filter(enchant -> enchant.getTranslationKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    private static StatusEffect findStatusEffectByKey(String key) {
        return Registry.STATUS_EFFECT.stream()
                .filter(effect -> effect.getName().getString().equals(key))
                .findFirst()
                .orElse(null);
    }

    private static String serialize(ItemStack stack) {
        NbtCompound compound = new NbtCompound();
        stack.writeNbt(compound);
        return compound.toString();
    }

    public void onSBLine(String string) {
        if (string.startsWith("╠ $ Монет:")) {
            String coins = string.substring("╠ $ Монет:".length()).trim();
            balance = new BigDecimal(coins);
        }
    }
}
