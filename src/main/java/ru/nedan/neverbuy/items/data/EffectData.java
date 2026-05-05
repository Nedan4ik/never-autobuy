package ru.nedan.neverbuy.items.data;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;

@Getter
@AllArgsConstructor
public class EffectData {
    private final StatusEffect effectType;
    private final int duration, amplifier;

    public static EffectData of(StatusEffect effectType, int duration, int amplifier) {
        return new EffectData(effectType, duration, amplifier);
    }

    public StatusEffectInstance getStatusEffect() {
        return new StatusEffectInstance(effectType, duration, amplifier);
    }

}
