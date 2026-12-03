/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.staminasurge.medical;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class EffectRegistry {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.MOB_EFFECTS, (String)"staminasurge");
    public static final RegistryObject<MobEffect> ENHANCED = EFFECTS.register("enhanced", EnhancedStaminaEffect::new);

    private EffectRegistry() {
    }

    public static final class EnhancedStaminaEffect
    extends MobEffect {
        public EnhancedStaminaEffect() {
            super(MobEffectCategory.BENEFICIAL, 16748902);
        }

        public boolean m_6584_(int duration, int amplifier) {
            return false;
        }
    }
}