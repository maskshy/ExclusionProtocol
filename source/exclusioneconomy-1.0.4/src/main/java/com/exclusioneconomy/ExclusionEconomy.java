/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  com.mojang.serialization.Codec
 *  net.minecraft.client.gui.screens.MenuScreens
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.flag.FeatureFlagSet
 *  net.minecraft.world.inventory.MenuType
 *  net.minecraft.world.item.BlockItem
 *  net.minecraft.world.item.CreativeModeTab
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.TooltipFlag
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.entity.BlockEntityType
 *  net.minecraft.world.level.block.entity.BlockEntityType$Builder
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.common.loot.IGlobalLootModifier
 *  net.minecraftforge.event.entity.player.PlayerEvent
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.ModLoadingContext
 *  net.minecraftforge.fml.common.Mod
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 *  net.minecraftforge.fml.config.IConfigSpec
 *  net.minecraftforge.fml.config.ModConfig$Type
 *  net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
 *  net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.ForgeRegistries$Keys
 *  net.minecraftforge.registries.IForgeRegistry
 *  net.minecraftforge.registries.RegistryObject
 *  org.jetbrains.annotations.Nullable
 */
package com.exclusioneconomy;

import com.exclusioneconomy.BillInjectModifier;
import com.exclusioneconomy.BlackMarketBlock;
import com.exclusioneconomy.BlackMarketBlockEntity;
import com.exclusioneconomy.BlackMarketMenu;
import com.exclusioneconomy.EEConfig;
import com.exclusioneconomy.LootTier;
import com.exclusioneconomy.ShopMenu;
import com.exclusioneconomy.ShopTerminalBlock;
import com.exclusioneconomy.ShopTerminalBlockEntity;
import com.exclusioneconomy.client.BlackMarketScreen;
import com.exclusioneconomy.client.ShopScreen;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

@Mod(value="exclusioneconomy")
public class ExclusionEconomy {
    public static final String MODID = "exclusioneconomy";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"exclusioneconomy");
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCKS, (String)"exclusioneconomy");
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCK_ENTITY_TYPES, (String)"exclusioneconomy");
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.MENU_TYPES, (String)"exclusioneconomy");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (String)"exclusioneconomy");
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT_MODIFIERS = DeferredRegister.create((ResourceKey)ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, (String)"exclusioneconomy");
    public static final RegistryObject<Codec<BillInjectModifier>> BILL_INJECT = LOOT_MODIFIERS.register("bill_inject", () -> BillInjectModifier.CODEC);
    public static final RegistryObject<Block> BLACK_MARKET_BLOCK = BLOCKS.register("black_market", BlackMarketBlock::new);
    public static final RegistryObject<Item> BLACK_MARKET_ITEM = ITEMS.register("black_market", () -> new BlockItem((Block)BLACK_MARKET_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BlackMarketBlockEntity>> BLACK_MARKET_BE = BLOCK_ENTITIES.register("black_market", () -> BlockEntityType.Builder.m_155273_(BlackMarketBlockEntity::new, (Block[])new Block[]{(Block)BLACK_MARKET_BLOCK.get()}).m_58966_(null));
    public static final RegistryObject<MenuType<BlackMarketMenu>> BLACK_MARKET_MENU = MENUS.register("black_market", () -> new MenuType(BlackMarketMenu::clientFactory, FeatureFlagSet.m_246902_()));
    public static final RegistryObject<Block> SHOP_TERMINAL = BLOCKS.register("shop_terminal", ShopTerminalBlock::new);
    public static final RegistryObject<Item> SHOP_TERMINAL_ITEM = ITEMS.register("shop_terminal", () -> new BlockItem((Block)SHOP_TERMINAL.get(), new Item.Properties()){

        public void m_7373_(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add((Component)Component.literal((String)"\u00a78\u4ee3\u53f7 WASP // \u5b57\u6bcd\u91cd\u7ec4\u534f\u8bae"));
            tooltip.add((Component)Component.literal((String)"\u00a78\u6d88\u8017\u949e\u7968\uff0c\u8c03\u5ea6\u7269\u8d44\u3002"));
        }
    });
    public static final RegistryObject<BlockEntityType<ShopTerminalBlockEntity>> SHOP_TERMINAL_BE = BLOCK_ENTITIES.register("shop_terminal", () -> BlockEntityType.Builder.m_155273_(ShopTerminalBlockEntity::new, (Block[])new Block[]{(Block)SHOP_TERMINAL.get()}).m_58966_(null));
    public static final RegistryObject<MenuType<ShopMenu>> SHOP_MENU = MENUS.register("shop_terminal", () -> new MenuType(ShopMenu::clientFactory, FeatureFlagSet.m_246902_()));
    public static final RegistryObject<Item> BILL_1 = ExclusionEconomy.reg("bill_1");
    public static final RegistryObject<Item> BILL_5 = ExclusionEconomy.reg("bill_5");
    public static final RegistryObject<Item> BILL_10 = ExclusionEconomy.reg("bill_10");
    public static final RegistryObject<Item> BILL_20 = ExclusionEconomy.reg("bill_20");
    public static final RegistryObject<Item> BILL_50 = ExclusionEconomy.reg("bill_50");
    public static final RegistryObject<Item> BILL_100 = ExclusionEconomy.reg("bill_100");
    public static final RegistryObject<Item> GOLD_INGOT = ExclusionEconomy.reg("gold_ingot");
    public static final RegistryObject<Item> ENCRYPTED_HDD = ExclusionEconomy.reg("encrypted_hdd");
    public static final RegistryObject<Item> SILENT_CORE_SHARD = ExclusionEconomy.reg("silent_core_shard");
    public static final RegistryObject<Item> ANOMALOUS_CRYSTAL = ExclusionEconomy.reg("anomalous_crystal");
    public static final RegistryObject<Item> MILITARY_WATCH = ExclusionEconomy.reg("military_watch");
    public static final RegistryObject<Item> PROTOTYPE_BOLT = ExclusionEconomy.reg("steel_pact_prototype_bolt");
    public static final RegistryObject<Item> COLD_SERUM = ExclusionEconomy.reg("white_cross_serum");
    public static final RegistryObject<Item> VINTAGE_LIQUEUR = ExclusionEconomy.reg("eternal_lamp_vintage");
    public static final RegistryObject<Item> ENCRYPTED_ARCHIVE = ExclusionEconomy.reg("ep_encrypted_archive");
    public static final RegistryObject<Item> JEWELRY_BOX = ExclusionEconomy.reg("prewar_jewelry_box");
    public static final RegistryObject<Item> MILITARY_PLATE = ExclusionEconomy.reg("steel_pact_plate");
    public static final RegistryObject<Item> AMMO_MOLD = ExclusionEconomy.reg("ammo_mold");
    public static final RegistryObject<Item> SERVO_MOTOR = ExclusionEconomy.reg("servo_motor");
    public static final RegistryObject<Item> COLD_VACCINE = ExclusionEconomy.reg("white_cross_vaccine");
    public static final RegistryObject<Item> REAGENT_KIT = ExclusionEconomy.reg("reagent_kit");
    public static final RegistryObject<Item> NEON_TUBE = ExclusionEconomy.reg("neon_tube");
    public static final RegistryObject<Item> LIMITED_VINYL = ExclusionEconomy.reg("limited_vinyl");
    public static final RegistryObject<Item> BASE_WINE_JAR = ExclusionEconomy.reg("eternal_lamp_base_wine");
    public static final RegistryObject<Item> COMBAT_DOCS = ExclusionEconomy.reg("ep_combat_docs");
    public static final RegistryObject<Item> MECHANICAL_CAMERA = ExclusionEconomy.reg("prewar_camera");
    public static final RegistryObject<Item> INDUSTRIAL_SCREW = ExclusionEconomy.reg("steel_pact_screw");
    public static final RegistryObject<Item> STEEL_OFFCUT = ExclusionEconomy.reg("steel_offcut");
    public static final RegistryObject<Item> SCRAP_GUN_PARTS = ExclusionEconomy.reg("scrap_gun_parts");
    public static final RegistryObject<Item> REAGENT_VIAL = ExclusionEconomy.reg("white_cross_vial");
    public static final RegistryObject<Item> DISPOSABLE_SYRINGE = ExclusionEconomy.reg("disposable_syringe");
    public static final RegistryObject<Item> BANDAGE_ROLL = ExclusionEconomy.reg("bandage_roll");
    public static final RegistryObject<Item> BULK_LIQUEUR_BOTTLE = ExclusionEconomy.reg("eternal_lamp_bottle");
    public static final RegistryObject<Item> SIGN_FRAGMENT = ExclusionEconomy.reg("sign_fragment");
    public static final RegistryObject<Item> COMMON_VINYL = ExclusionEconomy.reg("eternal_lamp_vinyl");
    public static final RegistryObject<Item> SUPPLY_BOX = ExclusionEconomy.reg("ep_package_box");
    public static final RegistryObject<Item> WORK_LOG = ExclusionEconomy.reg("ep_work_log");
    public static final RegistryObject<Item> ELECTRONIC_SCRAP = ExclusionEconomy.reg("electronic_scrap");
    public static final RegistryObject<Item> CANNED_FOOD = ExclusionEconomy.reg("canned_food");
    public static final RegistryObject<Item> OLD_BATTERY = ExclusionEconomy.reg("old_battery");
    public static final RegistryObject<Item> SCRAP_IRON = ExclusionEconomy.reg("scrap_iron");
    public static final RegistryObject<Item> RUSTED_IRON = ExclusionEconomy.reg("rusted_iron");
    public static final RegistryObject<Item> BROKEN_GLASS = ExclusionEconomy.reg("broken_glass");
    public static final RegistryObject<Item> WASTE_PAPER = ExclusionEconomy.reg("waste_paper");
    public static final RegistryObject<Item> SCRAP_CLOTH_ROLL = ExclusionEconomy.reg("scrap_cloth_roll");
    public static final RegistryObject<Item> EMPTY_CAN = ExclusionEconomy.reg("empty_can");
    public static final RegistryObject<Item> BURNT_CIRCUIT_BOARD = ExclusionEconomy.reg("burnt_circuit_board");
    public static final RegistryObject<Item> BROKEN_PIPE = ExclusionEconomy.reg("broken_pipe");
    public static final RegistryObject<Item> PLASTIC_CAP = ExclusionEconomy.reg("plastic_cap");
    public static final RegistryObject<Item> BROKEN_BULB = ExclusionEconomy.reg("broken_bulb");
    public static final RegistryObject<Item> EMPTY_CASING = ExclusionEconomy.reg("empty_casing");
    public static final RegistryObject<Item> OLD_NEWSPAPER = ExclusionEconomy.reg("old_newspaper");
    public static final RegistryObject<Item> SCRAP_WIRE = ExclusionEconomy.reg("scrap_wire");
    public static final RegistryObject<Item> BROKEN_WALKIE = ExclusionEconomy.reg("broken_walkie");
    public static final RegistryObject<Item> DAMP_MATCHES = ExclusionEconomy.reg("damp_matches");
    public static final RegistryObject<Item> BROKEN_WOOD = ExclusionEconomy.reg("broken_wood");
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("exclusion_economy", () -> CreativeModeTab.builder().m_257941_((Component)Component.translatable((String)"itemGroup.exclusioneconomy")).m_257737_(() -> ((Item)GOLD_INGOT.get()).m_7968_()).m_257501_((params, output) -> {
        output.accept((ItemLike)BLACK_MARKET_ITEM.get());
        output.accept((ItemLike)SHOP_TERMINAL_ITEM.get());
        output.accept((ItemLike)BILL_1.get());
        output.accept((ItemLike)BILL_5.get());
        output.accept((ItemLike)BILL_10.get());
        output.accept((ItemLike)BILL_20.get());
        output.accept((ItemLike)BILL_50.get());
        output.accept((ItemLike)BILL_100.get());
        output.accept((ItemLike)GOLD_INGOT.get());
        output.accept((ItemLike)ENCRYPTED_HDD.get());
        output.accept((ItemLike)SILENT_CORE_SHARD.get());
        output.accept((ItemLike)ANOMALOUS_CRYSTAL.get());
        output.accept((ItemLike)MILITARY_WATCH.get());
        output.accept((ItemLike)PROTOTYPE_BOLT.get());
        output.accept((ItemLike)COLD_SERUM.get());
        output.accept((ItemLike)VINTAGE_LIQUEUR.get());
        output.accept((ItemLike)ENCRYPTED_ARCHIVE.get());
        output.accept((ItemLike)JEWELRY_BOX.get());
        output.accept((ItemLike)MILITARY_PLATE.get());
        output.accept((ItemLike)AMMO_MOLD.get());
        output.accept((ItemLike)SERVO_MOTOR.get());
        output.accept((ItemLike)COLD_VACCINE.get());
        output.accept((ItemLike)REAGENT_KIT.get());
        output.accept((ItemLike)NEON_TUBE.get());
        output.accept((ItemLike)LIMITED_VINYL.get());
        output.accept((ItemLike)BASE_WINE_JAR.get());
        output.accept((ItemLike)COMBAT_DOCS.get());
        output.accept((ItemLike)MECHANICAL_CAMERA.get());
        output.accept((ItemLike)INDUSTRIAL_SCREW.get());
        output.accept((ItemLike)STEEL_OFFCUT.get());
        output.accept((ItemLike)SCRAP_GUN_PARTS.get());
        output.accept((ItemLike)REAGENT_VIAL.get());
        output.accept((ItemLike)DISPOSABLE_SYRINGE.get());
        output.accept((ItemLike)BANDAGE_ROLL.get());
        output.accept((ItemLike)BULK_LIQUEUR_BOTTLE.get());
        output.accept((ItemLike)SIGN_FRAGMENT.get());
        output.accept((ItemLike)COMMON_VINYL.get());
        output.accept((ItemLike)SUPPLY_BOX.get());
        output.accept((ItemLike)WORK_LOG.get());
        output.accept((ItemLike)ELECTRONIC_SCRAP.get());
        output.accept((ItemLike)CANNED_FOOD.get());
        output.accept((ItemLike)OLD_BATTERY.get());
        output.accept((ItemLike)SCRAP_IRON.get());
        output.accept((ItemLike)RUSTED_IRON.get());
        output.accept((ItemLike)BROKEN_GLASS.get());
        output.accept((ItemLike)WASTE_PAPER.get());
        output.accept((ItemLike)SCRAP_CLOTH_ROLL.get());
        output.accept((ItemLike)EMPTY_CAN.get());
        output.accept((ItemLike)BURNT_CIRCUIT_BOARD.get());
        output.accept((ItemLike)BROKEN_PIPE.get());
        output.accept((ItemLike)PLASTIC_CAP.get());
        output.accept((ItemLike)BROKEN_BULB.get());
        output.accept((ItemLike)EMPTY_CASING.get());
        output.accept((ItemLike)OLD_NEWSPAPER.get());
        output.accept((ItemLike)SCRAP_WIRE.get());
        output.accept((ItemLike)BROKEN_WALKIE.get());
        output.accept((ItemLike)DAMP_MATCHES.get());
        output.accept((ItemLike)BROKEN_WOOD.get());
    }).m_257652_());

    public ExclusionEconomy() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        BLOCKS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
        LOOT_MODIFIERS.register(bus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, (IConfigSpec)EEConfig.SPEC);
    }

    public static List<Item> tierItems(LootTier tier) {
        ArrayList<Item> r = new ArrayList<Item>(List.of((Item)GOLD_INGOT.get(), (Item)ENCRYPTED_HDD.get(), (Item)SILENT_CORE_SHARD.get(), (Item)ANOMALOUS_CRYSTAL.get(), (Item)MILITARY_WATCH.get(), (Item)PROTOTYPE_BOLT.get(), (Item)COLD_SERUM.get(), (Item)VINTAGE_LIQUEUR.get(), (Item)ENCRYPTED_ARCHIVE.get(), (Item)JEWELRY_BOX.get(), (Item)MILITARY_PLATE.get(), (Item)AMMO_MOLD.get(), (Item)SERVO_MOTOR.get(), (Item)COLD_VACCINE.get(), (Item)REAGENT_KIT.get(), (Item)NEON_TUBE.get(), (Item)LIMITED_VINYL.get(), (Item)BASE_WINE_JAR.get(), (Item)COMBAT_DOCS.get(), (Item)MECHANICAL_CAMERA.get(), (Item)INDUSTRIAL_SCREW.get(), (Item)STEEL_OFFCUT.get(), (Item)SCRAP_GUN_PARTS.get(), (Item)REAGENT_VIAL.get(), (Item)DISPOSABLE_SYRINGE.get(), (Item)BANDAGE_ROLL.get(), (Item)BULK_LIQUEUR_BOTTLE.get(), (Item)SIGN_FRAGMENT.get(), (Item)COMMON_VINYL.get(), (Item)SUPPLY_BOX.get(), (Item)WORK_LOG.get(), (Item)ELECTRONIC_SCRAP.get(), (Item)CANNED_FOOD.get(), (Item)OLD_BATTERY.get(), (Item)SCRAP_IRON.get(), (Item)RUSTED_IRON.get(), (Item)BROKEN_GLASS.get(), (Item)WASTE_PAPER.get(), (Item)SCRAP_CLOTH_ROLL.get(), (Item)EMPTY_CAN.get(), (Item)BURNT_CIRCUIT_BOARD.get(), (Item)BROKEN_PIPE.get(), (Item)PLASTIC_CAP.get(), (Item)BROKEN_BULB.get(), (Item)EMPTY_CASING.get(), (Item)OLD_NEWSPAPER.get(), (Item)SCRAP_WIRE.get(), (Item)BROKEN_WALKIE.get(), (Item)DAMP_MATCHES.get(), (Item)BROKEN_WOOD.get()));
        Item tacticalMedkit = (Item)ForgeRegistries.ITEMS.getValue(new ResourceLocation("staminasurge", "tactical_medkit"));
        if (tacticalMedkit != null) {
            r.add(10, tacticalMedkit);
        }
        int shift = tacticalMedkit != null ? 1 : 0;
        ArrayList<Item> out = r;
        return switch (tier) {
            default -> throw new IncompatibleClassChangeError();
            case LootTier.RED -> out.subList(0, 4);
            case LootTier.ORANGE -> out.subList(4, 10 + shift);
            case LootTier.YELLOW -> out.subList(10 + shift, 20 + shift);
            case LootTier.GREEN -> out.subList(20 + shift, 35 + shift);
            case LootTier.WHITE -> out.subList(35 + shift, 50 + shift);
        };
    }

    public static int faceValue(Item item) {
        if (item == BILL_1.get()) {
            return 1;
        }
        if (item == BILL_5.get()) {
            return 5;
        }
        if (item == BILL_10.get()) {
            return 10;
        }
        if (item == BILL_20.get()) {
            return 20;
        }
        if (item == BILL_50.get()) {
            return 50;
        }
        if (item == BILL_100.get()) {
            return 100;
        }
        return 0;
    }

    public static List<Item> billsDescending() {
        return List.of((Item)BILL_100.get(), (Item)BILL_50.get(), (Item)BILL_20.get(), (Item)BILL_10.get(), (Item)BILL_5.get(), (Item)BILL_1.get());
    }

    private static RegistryObject<Item> reg(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties()));
    }

    @Mod.EventBusSubscriber(modid="exclusioneconomy", value={Dist.CLIENT}, bus=Mod.EventBusSubscriber.Bus.MOD)
    public static class ClientSetup {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent e) {
            e.enqueueWork(() -> {
                MenuScreens.m_96206_((MenuType)((MenuType)BLACK_MARKET_MENU.get()), BlackMarketScreen::new);
                MenuScreens.m_96206_((MenuType)((MenuType)SHOP_MENU.get()), ShopScreen::new);
            });
        }
    }

    @Mod.EventBusSubscriber(modid="exclusioneconomy")
    public static class GameEvents {
        @SubscribeEvent
        public static void onPlayerClone(PlayerEvent.Clone e) {
            CompoundTag old = e.getOriginal().getPersistentData();
            CompoundTag fresh = e.getEntity().getPersistentData();
            fresh.m_128405_("ep_virtual_cash", old.m_128451_("ep_virtual_cash"));
        }

        @SubscribeEvent
        public static void onClose(PlayerEvent.InventoryCloseEvent e) {
            if (e.getMenu() instanceof BlackMarketMenu m) {
                m.blockEntity().setOpenMenu(null);
            }
        }
    }
}