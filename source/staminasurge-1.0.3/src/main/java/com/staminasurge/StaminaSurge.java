/*
 * Stamina Surge - Main Mod Entry Point
 * Fixed: server-side login event registration, version 1.0.3
 */
package com.staminasurge;

import com.mojang.logging.LogUtils;
import com.staminasurge.SsConfig;
import com.staminasurge.client.ClientExecutor;
import com.staminasurge.client.ParCoolConfigPatch;
import com.staminasurge.client.StaminaHudOverlay;
import com.staminasurge.medical.EffectRegistry;
import com.staminasurge.medical.EnhancerBuffScheduler;
import com.staminasurge.medical.HpRefillScheduler;
import com.staminasurge.medical.MedicalRegistry;
import com.staminasurge.network.RefillRequestPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.IConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;

@Mod("staminasurge")
public class StaminaSurge {
    public static final String MODID = "staminasurge";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("staminasurge", "main"), () -> "1", "1"::equals, "1"::equals);

    public StaminaSurge() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        MedicalRegistry.ITEMS.register(modEventBus);
        EffectRegistry.EFFECTS.register(modEventBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, (IConfigSpec) SsConfig.SPEC);
        MedicalRegistry.TABS.register(modEventBus);
        CHANNEL.registerMessage(0, RefillRequestPacket.class, RefillRequestPacket::encode, RefillRequestPacket::decode, RefillRequestPacket::handle);

        // Server-side listeners (always registered)
        MinecraftForge.EVENT_BUS.addListener(this::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(this::onServerStarted);
        MinecraftForge.EVENT_BUS.addListener(this::onPlayerLogin); // Server player login for enhancer persistence

        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.addListener(ClientExecutor::tick);
            modEventBus.addListener(this::onRegisterGuiOverlays);
            modEventBus.addListener(this::onClientSetup);
        }

        LOGGER.info("StaminaSurge booting 1.0.3: custom stamina HUD (ParCool native bar retired)");
    }

    private void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "stamina_hud", (IGuiOverlay) new StaminaHudOverlay());
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(ParCoolConfigPatch::apply);
    }

    private void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        EnhancerBuffScheduler.tick(server);
        HpRefillScheduler.tick(server);
    }

    private void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        ((GameRules.BooleanValue) server.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION)).set(false, server);
        LOGGER.info("[EP] Constitution: hunger restored, natural food regen OFF (20HP rule)");
    }

    private void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp) {
            EnhancerBuffScheduler.onPlayerLogin(sp);
        }
    }
}