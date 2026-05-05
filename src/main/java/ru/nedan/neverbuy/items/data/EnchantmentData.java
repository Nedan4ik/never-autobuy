package ru.nedan.neverbuy.items.data;

import lombok.Getter;
import net.minecraft.enchantment.Enchantment;

@Getter
public class EnchantmentData {
    private final Enchantment enchantment;
    private final int level;

    public EnchantmentData(Enchantment enchantment, int level) {
        this.enchantment = enchantment;
        this.level = level;
    }

    public static EnchantmentData of(Enchantment enchantment, int level) {
        return new EnchantmentData(enchantment, level);
    }

    @Override
    public String toString() {
        return "EnchantmentData{" +
                "enchantment='" + enchantment + '\'' +
                ", level='" + level + '\'' +
                '}';
    }
}
