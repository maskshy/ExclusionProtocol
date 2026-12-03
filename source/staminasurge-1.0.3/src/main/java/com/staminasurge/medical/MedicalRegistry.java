/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.item.CreativeModeTab
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 */
package com.staminasurge.medical;

import com.staminasurge.medical.StaminaEnhancerItem;
import com.staminasurge.medical.StaminaInjectorItem;
import com.staminasurge.medical.TacticalMedkitItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class MedicalRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"staminasurge");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create((ResourceKey)Registries.f_279569_, (String)"staminasurge");
    public static final RegistryObject<Item> STAMINA_INJECTOR = ITEMS.register("stamina_injector", () -> new StaminaInjectorItem(new Item.Properties().m_41487_(16)));
    public static final RegistryObject<Item> STAMINA_ENHANCER = ITEMS.register("stamina_enhancer", () -> new StaminaEnhancerItem(new Item.Properties().m_41487_(16)));
    public static final RegistryObject<Item> TACTICAL_MEDKIT = ITEMS.register("tactical_medkit", () -> new TacticalMedkitItem(new Item.Properties().m_41487_(16)));
    public static final RegistryObject<CreativeModeTab> STAMINA_TAB = TABS.register("main", () -> CreativeModeTab.builder().m_257941_((Component)Component.m_237115_((String)"itemGroup.staminasurge.main")).m_257737_(() -> new ItemStack((ItemLike)STAMINA_INJECTOR.get())).m_257501_((params, output) -> {
        output.m_246326_((ItemLike)STAMINA_INJECTOR.get());
        output.m_246326_((ItemLike)STAMINA_ENHANCER.get());
        output.m_246326_((ItemLike)TACTICAL_MEDKIT.get());
    }).m_257652_());

    private MedicalRegistry() {
    }
}