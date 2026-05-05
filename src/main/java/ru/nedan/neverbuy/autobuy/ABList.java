package ru.nedan.neverbuy.autobuy;

import lombok.Getter;
import ru.nedan.neverbuy.items.data.AttributeData;
import ru.nedan.neverbuy.items.data.EffectData;
import ru.nedan.neverbuy.items.data.EnchantmentData;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import ru.nedan.neverbuy.items.CollectItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static net.minecraft.enchantment.Enchantments.*;
import static net.minecraft.entity.attribute.EntityAttributeModifier.Operation.*;
import static net.minecraft.entity.attribute.EntityAttributes.*;
import static net.minecraft.entity.effect.StatusEffects.*;
import static net.minecraft.item.Items.*;

public class ABList {
    @Getter
    private static final List<CollectItem> AB_ITEMS = new ArrayList<>();

    private final CollectItem enchantedGoldenApple = new CollectItem()
            .setName("Чарка")
            .setItem(ENCHANTED_GOLDEN_APPLE)
            .setStack(ENCHANTED_GOLDEN_APPLE.getDefaultStack());

    private final CollectItem helmetKrush = new CollectItem()
            .setName("Шлем крушителя")
            .setItem(NETHERITE_HELMET)
            .setStack(enchant(NETHERITE_HELMET))
            .addEnchantments(
                    EnchantmentData.of(AQUA_AFFINITY, 1),
                    EnchantmentData.of(RESPIRATION, 3)
            );

    private final CollectItem chestplateKrush = new CollectItem()
            .setName("Нагрудник крушителя")
            .setItem(NETHERITE_CHESTPLATE)
            .setStack(enchant(NETHERITE_CHESTPLATE));

    private final CollectItem leggingsKrush = new CollectItem()
            .setName("Поножи крушителя")
            .setItem(NETHERITE_LEGGINGS)
            .setStack(enchant(NETHERITE_LEGGINGS));

    private final CollectItem bootsKrush = new CollectItem()
            .setName("Ботинки крушителя")
            .setItem(NETHERITE_BOOTS)
            .setStack(enchant(NETHERITE_BOOTS))
            .addEnchantments(
                    EnchantmentData.of(DEPTH_STRIDER, 3),
                    EnchantmentData.of(FEATHER_FALLING, 4),
                    EnchantmentData.of(SOUL_SPEED, 3)
            );

    private final CollectItem swordKrush = new CollectItem()
            .setName("Меч Крушителя")
            .setItem(NETHERITE_SWORD)
            .setStack(enchant(NETHERITE_SWORD))
            .addEnchantments(
                    EnchantmentData.of(BANE_OF_ARTHROPODS, 7),
                    EnchantmentData.of(SHARPNESS, 7),
                    EnchantmentData.of(SMITE, 7),
                    EnchantmentData.of(FIRE_ASPECT, 2),
                    EnchantmentData.of(LOOTING, 5),
                    EnchantmentData.of(MENDING, 1),
                    EnchantmentData.of(SWEEPING, 3),
                    EnchantmentData.of(UNBREAKING, 5)
            )
            .addTooltips("Вампиризм II", "Детекция III", "Опытный III", "Яд III", "Окисление II");

    private final CollectItem pickaxKrush = new CollectItem()
            .setName("Кирка Крушителя")
            .setItem(NETHERITE_PICKAXE)
            .setStack(enchant(NETHERITE_PICKAXE))
            .addEnchantments(
                    EnchantmentData.of(EFFICIENCY, 10),
                    EnchantmentData.of(FORTUNE, 5),
                    EnchantmentData.of(MENDING, 1),
                    EnchantmentData.of(UNBREAKING, 5)
            )
            .addTooltips("Магнит", "Пингер", "Паутина", "Бульдозер II", "Авто-Плавка", "Опытный III");

    private final CollectItem sphereKey = new CollectItem()
            .setName("Отмычка к сферам")
            .setItem(TRIPWIRE_HOOK)
            .setStack(enchant(TRIPWIRE_HOOK))
            .addTooltips("Этой отмычкой можно", "Открыть хранилище", "С Сферами");

    private final CollectItem trap = new CollectItem()
            .setName("Трапка")
            .setItem(NETHERITE_SCRAP)
            .setStack(NETHERITE_SCRAP.getDefaultStack())
            .setTag("trap");

    private final CollectItem aura = new CollectItem()
            .setName("Божья Аура")
            .setItem(PHANTOM_MEMBRANE)
            .setStack(PHANTOM_MEMBRANE.getDefaultStack())
            .setTag("godsaura");

    private final CollectItem elytra = new CollectItem()
            .setName("Элитры")
            .setItem(ELYTRA)
            .setStack(enchant(ELYTRA))
            .addEnchantments(
                    EnchantmentData.of(UNBREAKING, 5),
                    EnchantmentData.of(MENDING, 1)
            );

    private final CollectItem tierWhite = new CollectItem()
            .setName("Таер Вайт")
            .setItem(TNT)
            .setStack(TNT.getDefaultStack())
            .setTag("tier1");

    private final CollectItem tierBlack = new CollectItem()
            .setName("Таер Блэк")
            .setItem(TNT)
            .setStack(TNT.getDefaultStack())
            .setTag("tier2");

    private final CollectItem potionOtrizhka = new CollectItem()
            .setName("Зелье Отрыжки")
            .setStack(getPotionWithColor(SPLASH_POTION.getDefaultStack(), 16737792))
            .setItem(SPLASH_POTION)
            .addEffects(
                    EffectData.of(BLINDNESS, 200, 0),
                    EffectData.of(GLOWING, 3600, 0),
                    EffectData.of(HUNGER, 1800, 10),
                    EffectData.of(SLOWNESS, 3600, 2),
                    EffectData.of(WITHER, 600, 4)
            );

    private final CollectItem potionPobeditela = new CollectItem()
            .setName("Зелье Победителя")
            .setStack(getPotionWithColor(SPLASH_POTION.getDefaultStack(), 65280))
            .setItem(SPLASH_POTION)
            .addEffects(
                    EffectData.of(HEALTH_BOOST, 3600, 1),
                    EffectData.of(RESISTANCE, 1200, 0),
                    EffectData.of(INVISIBILITY, 18000, 0),
                    EffectData.of(REGENERATION, 1200, 1)
            );

    private final CollectItem potionMedic = new CollectItem()
            .setName("Зелье Медика")
            .setItem(SPLASH_POTION)
            .setStack(getPotionWithColor(SPLASH_POTION.getDefaultStack(), 16711935))
            .addEffects(
                    EffectData.of(HEALTH_BOOST, 900, 2),
                    EffectData.of(REGENERATION, 900, 2)
            );

    private final CollectItem potionSernaya = new CollectItem()
            .setName("Серная Кислота")
            .setStack(getPotionWithColor(SPLASH_POTION.getDefaultStack(), 10092339))
            .setItem(SPLASH_POTION)
            .addEffects(
                    EffectData.of(POISON, 1000, 1),
                    EffectData.of(SLOWNESS, 1800, 3),
                    EffectData.of(WEAKNESS, 1800, 2),
                    EffectData.of(WITHER, 600, 4)
            );

    private final CollectItem potionAgent = new CollectItem()
            .setName("Зелье Агента")
            .setStack(getPotionWithColor(SPLASH_POTION.getDefaultStack(), 16776960))
            .setItem(SPLASH_POTION)
            .addEffects(
                    EffectData.of(INVISIBILITY, 18000, 0),
                    EffectData.of(FIRE_RESISTANCE, 18000, 0),
                    EffectData.of(SPEED, 18000, 2),
                    EffectData.of(HASTE, 3600, 0),
                    EffectData.of(STRENGTH, 6000, 2)
            );

    private final CollectItem potionKilleraFull = new CollectItem()
            .setName("Зелье Киллера")
            .setStack(getPotionWithColor(SPLASH_POTION.getDefaultStack(), 13369344))
            .setItem(SPLASH_POTION)
            .addEffects(
                    EffectData.of(RESISTANCE, 3600, 0),
                    EffectData.of(STRENGTH, 1800, 3)
            );

    private final CollectItem andromeda = new CollectItem()
            .setName("Сфера Андромеды")
            .setItem(PLAYER_HEAD)
            .setStack(getWithSkullOwner("e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNDRmZmUzZjM1OGYyMDliYWQ4ZmZmNGRjNDgyNDVkOWJhZjBhMDMxYjNjMWVlNmI3NTg0NjBhMzM5YjE1MTllMiJ9fX0", new int[]{-409043918, -1171898787, -1747900738, 1613574445}))
            .addAttributes(
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 3, ADDITION),
                    AttributeData.of(GENERIC_MOVEMENT_SPEED, 0.15, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_MAX_HEALTH, -4, ADDITION),
                    AttributeData.of(GENERIC_ARMOR, 2, ADDITION)
            );

    private final CollectItem titan = new CollectItem()
            .setName("Сфера Титана")
            .setItem(PLAYER_HEAD)
            .setStack(getWithSkullOwner("e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTAzN2JiYmViNjJlMTAyMGRmOWEwNmM0ZWRkNjAzMzBlNzA2MzBkMDkwZjA5NGQ4Nzc2YzJiZDEzNWRlYzIyIn19fQ", new int[]{948851494, 1905995944, -1587568059, -1930302791}))
            .addAttributes(
                    AttributeData.of(GENERIC_ARMOR, 2, ADDITION),
                    AttributeData.of(GENERIC_ARMOR_TOUGHNESS, 3, ADDITION),
                    AttributeData.of(GENERIC_MOVEMENT_SPEED, -0.15, MULTIPLY_BASE)
            );

    private final CollectItem apollon = new CollectItem()
            .setName("Сфера Аполлона")
            .setItem(PLAYER_HEAD)
            .setStack(getWithSkullOwner("e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNjQxMTdiNjAxOGZlZjBkNTE1NjcyMTczZTNiMjZlNjYwZDY1MWU1ODc2YmE2ZDAzZTUzNDIyNzBjNDliZWM4MCJ9fX0", new int[]{-583276185, 1226649644, -1204324405, -1669610114}))
            .addAttributes(
                    AttributeData.of(GENERIC_MOVEMENT_SPEED, -0.1, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 4, ADDITION)
            );

    private final CollectItem astrey = new CollectItem()
            .setName("Сфера Астрея")
            .setItem(PLAYER_HEAD)
            .setStack(getWithSkullOwner("e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMWE1YWFkZDUyYTVmYWI5NzA4ODE0NTFhZGY1NmZiYjQ5M2EzNTg1NmVhOTZmNTRlMzJlZWE2NjJkNzg3ZWQyMCJ9fX0", new int[]{1973113463,39597456,-1350933335,352009817}))
            .addAttributes(
                    AttributeData.of(GENERIC_ATTACK_SPEED, -0.15, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 3, ADDITION),
                    AttributeData.of(GENERIC_MAX_HEALTH, 4, ADDITION)
            );

    private final CollectItem osiris = new CollectItem()
            .setName("Сфера Осириса")
            .setItem(PLAYER_HEAD)
            .setStack(getWithSkullOwner("e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZDgxMzYzNWJkODZiMTcxYmJlMTQzYWQ3MWUwOTAyMjkyNjQ5Y2IzYWI4NDQwZWQwMGY4NWNhNmNhMzgyOTkzNiJ9fX0", new int[]{-344931716, -1185402122, -1547537939, -733767741}))
            .addAttributes(
                    AttributeData.of(GENERIC_ATTACK_KNOCKBACK, 0.15, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_KNOCKBACK_RESISTANCE, -0.15, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_ARMOR, 2, ADDITION)
            );

    private final CollectItem pandora = new CollectItem()
            .setName("Сфера Пандоры")
            .setItem(PLAYER_HEAD)
            .setStack(getWithSkullOwner("e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOGU1MWU2NWViNDA1Mjc3MjM4MmM5ZTUwN2E1NGJkZWQ0M2UzOWY3NTViNWRkZjU1YjNmMzk0NDNjZWQ0NjdmNCJ9fX0", new int[]{-1353476096, 948187814, -1596066254, 111158627}))
            .addAttributes(
                    AttributeData.of(GENERIC_MOVEMENT_SPEED, 0.1, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 0.25, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_ARMOR, -0.1, MULTIPLY_BASE)
            );

    private final CollectItem himeri = new CollectItem()
            .setName("Сфера Химеры")
            .setItem(PLAYER_HEAD)
            .setStack(getWithSkullOwner("e3RleHR1cmVzOntTS0lOOnt1cmw6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOWZhYmVlZDQyNGIyNTJhODk0NWE2NDQyYjQ2MmQ1ZjMxNDcwMWE4MTZkYTJkMGE2OWNjZGZjZmQ3NDZlNTg4ZSJ9fX0", new int[]{-259687615, 1038236524, -1643836608, -598286448}))
            .addAttributes(
                    AttributeData.of(GENERIC_MAX_HEALTH, -2, ADDITION),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 3, ADDITION),
                    AttributeData.of(GENERIC_ATTACK_SPEED, 0.15, MULTIPLY_BASE)
            );

    private final CollectItem talCrush = new CollectItem()
            .setName("Талисман Крушителя")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 3, ADDITION),
                    AttributeData.of(GENERIC_ARMOR_TOUGHNESS, 2, ADDITION),
                    AttributeData.of(GENERIC_ARMOR, 2, ADDITION),
                    AttributeData.of(GENERIC_MAX_HEALTH, 4, ADDITION)
            );

    private final CollectItem talKaratel = new CollectItem()
            .setName("Талисман Карателя")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_MOVEMENT_SPEED, 0.1, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_MAX_HEALTH, -4, ADDITION),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 7, ADDITION)
            );

    private final CollectItem talGarmonii = new CollectItem()
            .setName("Талисман Гармонии")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_ARMOR, 2, ADDITION),
                    AttributeData.of(GENERIC_MAX_HEALTH, 2, ADDITION),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 2, ADDITION)
            );

    private final CollectItem talGrani = new CollectItem()
            .setName("Талисман Грани")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_MOVEMENT_SPEED, 0.15, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_MAX_HEALTH, -4, ADDITION),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 3, ADDITION)
            );

    private final CollectItem talDedala = new CollectItem()
            .setName("Талисман Дедала")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_MAX_HEALTH, -4, ADDITION),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 5, ADDITION)
            );

    private final CollectItem talTritona = new CollectItem()
            .setName("Талисман Тритона")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_ARMOR, 2, ADDITION),
                    AttributeData.of(GENERIC_ARMOR_TOUGHNESS, -2, ADDITION),
                    AttributeData.of(GENERIC_MAX_HEALTH, 2, ADDITION)
            );

    private final CollectItem talFenix = new CollectItem()
            .setName("Талисман Феникса")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_ATTACK_SPEED, 0.1, MULTIPLY_BASE),
                    AttributeData.of(GENERIC_MAX_HEALTH, 6, ADDITION)
            );

    private final CollectItem talEchidna = new CollectItem()
            .setName("Талисман Ехидны")
            .setItem(TOTEM_OF_UNDYING)
            .setStack(enchant(TOTEM_OF_UNDYING))
            .addAttributes(
                    AttributeData.of(GENERIC_ARMOR, -2, ADDITION),
                    AttributeData.of(GENERIC_ARMOR_TOUGHNESS, -2, ADDITION),
                    AttributeData.of(GENERIC_MAX_HEALTH, -4, ADDITION),
                    AttributeData.of(GENERIC_ATTACK_DAMAGE, 6, ADDITION)
            );

    public ABList() {
        addChecksValidArmor(helmetKrush);
        addChecksValidArmor(chestplateKrush);
        addChecksValidArmor(leggingsKrush);
        addChecksValidArmor(bootsKrush);

        reload();
    }

    private static ItemStack enchant(Item item) {
        ItemStack stack = new ItemStack(item);

        stack.addEnchantment(UNBREAKING, 1);

        return stack;
    }

    private static ItemStack getPotionWithColor(ItemStack stack, int value) {
        NbtCompound nbt = new NbtCompound();

        nbt.putInt("CustomPotionColor", value);

        stack.setTag(nbt);
        stack.addEnchantment(UNBREAKING, 1);

        return stack;
    }

    private static ItemStack getWithSkullOwner(String owner, int[] id) {
        ItemStack stack = new ItemStack(Items.PLAYER_HEAD);

        NbtCompound main = new NbtCompound();
        NbtCompound skullOwner = new NbtCompound();
        NbtCompound properties = new NbtCompound();
        NbtList textures = new NbtList();
        NbtCompound texture = new NbtCompound();

        texture.putString("Value", owner);
        textures.add(texture);

        properties.put("textures", textures);
        skullOwner.put("Properties", properties);

        skullOwner.putIntArray("Id", id);
        main.put("SkullOwner", skullOwner);

        stack.setTag(main);

        return stack;
    }

    private static void addChecksValidArmor(CollectItem item) {
        item.addEnchantments(
                new EnchantmentData(UNBREAKING, 5),
                new EnchantmentData(PROTECTION, 5),
                new EnchantmentData(PROJECTILE_PROTECTION, 5),
                new EnchantmentData(BLAST_PROTECTION, 5),
                new EnchantmentData(MENDING, 1),
                new EnchantmentData(FIRE_PROTECTION,5)
        );
    }

    private void reload() {
        AB_ITEMS.addAll(Arrays.asList(
                helmetKrush, chestplateKrush, leggingsKrush, bootsKrush, swordKrush, pickaxKrush,
                enchantedGoldenApple, sphereKey, trap, aura, elytra, tierWhite, tierBlack, potionOtrizhka, potionPobeditela, potionMedic, potionSernaya, potionAgent, potionKilleraFull,
                andromeda, titan, apollon, astrey, osiris, pandora, himeri, talCrush, talKaratel, talGarmonii, talGrani, talDedala, talTritona, talFenix, talEchidna
        ));
    }

    public static CollectItem fromStack(ItemStack stack) {
        return AB_ITEMS.stream()
                .filter(abItem -> CollectItem.CHECKER.test(stack, abItem))
                .findFirst()
                .orElse(null);
    }

    public static CollectItem fromName(String name) {
        return AB_ITEMS.stream()
                .filter(abItem -> name.contains(abItem.getName()))
                .findFirst()
                .orElse(null);
    }

}
