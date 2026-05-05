package ru.nedan.neverbuy.items;

import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.Getter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.potion.PotionUtil;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.TextColor;
import net.minecraft.util.ChatUtil;
import net.minecraft.util.Formatting;
import ru.nedan.neverbuy.utils.Pair;
import net.minecraft.util.registry.Registry;
import ru.nedan.neverbuy.items.data.AttributeData;
import ru.nedan.neverbuy.items.data.EffectData;
import ru.nedan.neverbuy.items.data.EnchantmentData;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

@Getter
public class CollectItem {
    private String name;
    private BigDecimal price = new BigDecimal(100);
    private Item item;
    private ItemStack stack;

    private final List<AttributeData> attributesData = Lists.newArrayList();
    private final List<EnchantmentData> enchantmentsData = Lists.newArrayList();
    private final List<String> tooltip = new ArrayList<>();
    private final List<EffectData> effects = new ArrayList<>();
    private String uniqueId;
    private String tag;
    private Pair<String, int[]> skullOwner;

    public boolean isClient;

    public CollectItem setClient(boolean client) {
        isClient = client;
        return this;
    }

    public static BiPredicate<ItemStack, CollectItem> CHECKER = (itemStack, abItem) -> {
        if (itemStack.getItem() != abItem.getItem()) return false;

        MinecraftClient mc = MinecraftClient.getInstance();

        List<String> strings = itemStack.getTooltip(mc.player, TooltipContext.Default.ADVANCED).stream().map(text -> ChatUtil.stripTextFormat(text.getString())).collect(Collectors.toList());
  /*      for (String abLine : abItem.tooltip) {
            boolean matched = strings.stream().anyMatch(line -> {
                boolean equals = line.equalsIgnoreCase(abLine);
                if (!equals) {
                    System.out.println("Not matched:");
                    System.out.println("Stack tooltip: \"" + line + "\"");
                    System.out.println("CollectItem:   \"" + abLine + "\"");
                }
                return equals;
            });

            if (!matched) {
                System.out.println("No match found for: " + abLine);
            }
        }*/

        boolean tooltipMatch = abItem.tooltip.stream().allMatch(abLine ->
                strings.stream().anyMatch(line -> line.toLowerCase().contains(abLine.toLowerCase()))
        );

        boolean tagMatch = abItem.tag == null || abItem.tag.isEmpty() || (itemStack.getTag() != null && itemStack.getTag().toString().toLowerCase().contains(abItem.tag.toLowerCase()));

        Map<Enchantment, Integer> stackEnchants = EnchantmentHelper.get(itemStack);
        boolean enchantmentsMatch = abItem.enchantmentsData.stream()
                .allMatch(entry -> Objects.equals(stackEnchants.getOrDefault(entry.getEnchantment(), -1), entry.getLevel()));

        boolean effectsMatch = abItem.effects.stream()
                .allMatch(effect -> {
                    if (itemStack.getItem() instanceof PotionItem) {
                        List<StatusEffectInstance> stackEffects = PotionUtil.getPotionEffects(itemStack);

                        return stackEffects.stream().anyMatch(e ->
                                e.getEffectType().equals(effect.getEffectType()) &&
                                        e.getDuration() >= effect.getDuration() &&
                                        e.getAmplifier() >= effect.getAmplifier());
                    }
                    return false;
                });

        return effectsMatch && tooltipMatch && tagMatch && enchantmentsMatch && containsAllAttributes(itemStack, abItem.attributesData);
    };

    private static boolean containsAllAttributes(ItemStack stack, List<AttributeData> attributes) {
        Multimap<EntityAttribute, EntityAttributeModifier> stackAttributes = stack.getAttributeModifiers(EquipmentSlot.OFFHAND);
        return stackAttributes.size() == attributes.size() &&
                stackAttributes.entries().stream()
                        .allMatch(entry -> containsAttribute(entry.getKey(), entry.getValue().getValue(), entry.getValue().getOperation(), attributes));
    }

    private static boolean containsAttribute(EntityAttribute attribute, double value, EntityAttributeModifier.Operation operation, List<AttributeData> attributes) {
        return attributes.stream()
                .anyMatch(attr -> {
                    boolean matchesAttribute = attr.getAttribute() == attribute;
                    boolean matchesValue = attr.getValue() == value;
                    boolean matchesOperation = attr.getType() == operation;

                    return matchesAttribute && matchesValue && matchesOperation;
                });
    }

    public CollectItem setTag(String tag) {
        this.tag = tag;
        return this;
    }

    public CollectItem setStack(ItemStack stack) {
        this.stack = stack;
        return this;
    }

    public CollectItem setSkullOwner(String string, int[] ints) {
        this.skullOwner = new Pair<>(string, ints);
        return this;
    }

    public ItemStack getStack() {
        if (stack == null) return this.item.getDefaultStack();

        return stack;
    }

    public CollectItem setName(String name) {
        this.name = name;
        return this;
    }

    public CollectItem setItem(Item item) {
        this.item = item;
        return this;
    }

    public CollectItem setPrice(BigDecimal price) {
        this.price = price;
        return this;
    }

    public CollectItem addAttributes(AttributeData... attributeData) {
        this.attributesData.addAll(Arrays.asList(attributeData));
        return this;
    }

    public CollectItem addEffects(EffectData... effectData) {
        this.effects.addAll(Arrays.asList(effectData));
        return this;
    }

    public CollectItem addEnchantments(EnchantmentData... enchantmentsData) {
        this.enchantmentsData.addAll(Arrays.asList(enchantmentsData));
        return this;
    }

    public CollectItem addTooltips(String... tooltips) {
        this.tooltip.addAll(Arrays.asList(tooltips));
        return this;
    }

    public void read(JsonObject itemObject) {
        if (itemObject.has("tag")) {
            setTag(itemObject.get("tag").getAsString());
        }

        this.item = this.getStack().getItem();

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
                    addAttributes(attrData);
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
                    addEnchantments(enchData);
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
                    EffectData effectData = new EffectData(effectType, duration, amplifier);
                    addEffects(effectData);
                }
            }
        }

        if (itemObject.has("tooltip")) {
            JsonArray tooltipArray = itemObject.getAsJsonArray("tooltip");
            List<String> tooltips = new ArrayList<>();
            for (JsonElement lineElem : tooltipArray) {
                tooltips.add(lineElem.getAsString());
            }
            addTooltips(tooltips.toArray(new String[0]));
        }
    }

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
                .filter(effect -> effect.getTranslationKey().equals(key))
                .findFirst()
                .orElse(null);
    }

    public CollectItem generateUniqueID() {
        try {
            StringBuilder builder = new StringBuilder();

            builder.append(name != null ? name : "");
            builder.append(item != null ? Registry.ITEM.getId(item).toString() : "");

            for (AttributeData attribute : attributesData) {
                builder.append(attribute.getAttribute().getTranslationKey());
                builder.append(attribute.getValue());
                builder.append(attribute.getType().toString());
            }

            for (EnchantmentData enchantment : enchantmentsData) {
                builder.append(enchantment.getEnchantment().getTranslationKey());
                builder.append(enchantment.getLevel());
            }

            for (EffectData effect : effects) {
                builder.append(effect.getEffectType().getName().getString());
                builder.append(effect.getAmplifier());
                builder.append(effect.getDuration());
            }

            for (String line : tooltip) {
                builder.append(line);
            }

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(builder.toString().getBytes(StandardCharsets.UTF_8));

            this.uniqueId = bytesToHex(hash);

            return this;
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
        return this;
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            hexString.append(String.format("%02x", b));
        }
        return hexString.toString();
    }

    ItemStack cached;
    public ItemStack buildItemStack() {
        if (cached != null) return cached;

        ItemStack stack = new ItemStack(item);

        if (this.skullOwner != null) {
            NbtCompound main = new NbtCompound();
            NbtCompound skullOwner = new NbtCompound();
            NbtCompound properties = new NbtCompound();
            NbtList textures = new NbtList();
            NbtCompound texture = new NbtCompound();

            texture.putString("Value", this.skullOwner.getLeft());
            textures.add(texture);

            properties.put("textures", textures);
            skullOwner.put("Properties", properties);

            skullOwner.putIntArray("Id", this.skullOwner.getRight());
            main.put("SkullOwner", skullOwner);

            stack.setTag(main);
        }

        if (name != null && !name.isEmpty()) {
            stack.setCustomName(new LiteralText(name).setStyle(Style.EMPTY.withItalic(false).withBold(false).withUnderline(false).withColor(TextColor.fromFormatting(Formatting.WHITE))));
        }

        if (!effects.isEmpty()) {
            NbtList effectList = new NbtList();
            for (EffectData effectData : effects) {
                NbtCompound effectTag = new NbtCompound();
                effectTag.putByte("Id", (byte) StatusEffect.getRawId(effectData.getEffectType()));
                effectTag.putInt("Amplifier", effectData.getAmplifier());
                effectTag.putInt("Duration", effectData.getDuration());
                effectList.add(effectTag);
            }
            stack.getOrCreateTag().put("CustomPotionEffects", effectList);
        }

        if (!enchantmentsData.isEmpty()) {
            Map<Enchantment, Integer> enchants = new HashMap<>();
            for (EnchantmentData ench : enchantmentsData) {
                enchants.put(ench.getEnchantment(), ench.getLevel());
            }
            EnchantmentHelper.set(enchants, stack);
        }

        if (!attributesData.isEmpty()) {
            for (AttributeData attr : attributesData) {
                EntityAttribute attribute = attr.getAttribute();
                EntityAttributeModifier modifier = new EntityAttributeModifier(
                        UUID.randomUUID(),
                        attribute.getTranslationKey(),
                        attr.getValue(),
                        attr.getType()
                );
                stack.addAttributeModifier(attribute, modifier, EquipmentSlot.OFFHAND);
            }
        }

        if (!tooltip.isEmpty()) {
            NbtCompound displayTag = stack.getOrCreateSubTag("display");
            NbtList loreList = new NbtList();

            for (String line : tooltip) {
                String priceText = "[\"\",{\"italic\":false,\"color\":\"gray\",\"text\":\"" + line + "\"}]";
                loreList.add(NbtString.of(priceText));
            }

            displayTag.put("Lore", loreList);
        }

        String tag = this.tag;

        if (tag != null && !tag.isEmpty()) {
            stack.getOrCreateTag().putString("AutoTag", tag);
        }

        cached = stack;
        return stack;
    }
}
