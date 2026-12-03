/*
 * Stamina Surge - Enhancer Buff Scheduler
 * Fixed: server-side only attribute probing, proper persistence, thread-safe
 */
package com.staminasurge.medical;

import com.staminasurge.SsConfig;
import com.staminasurge.StaminaSurge;
import com.staminasurge.medical.EffectRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EnhancerBuffScheduler {
    private static final UUID MOD_MAX_ID = UUID.fromString("7f2e4a91-3b6c-4d58-9a11-01a2b3c4d5e6");
    private static final UUID MOD_RECOVERY_ID = UUID.fromString("8e3f5b02-4c7d-4e69-8b22-0f1e2d3c4b5a");
    private static final String PERSIST_KEY = "ep_enhancer_expiry";
    private static final ConcurrentHashMap<UUID, Long> EXPIRY = new ConcurrentHashMap<>();
    private static volatile Attribute attrMax;
    private static volatile Attribute attrRecovery;
    private static volatile boolean probed = false;

    private EnhancerBuffScheduler() {}

    static int durationTicks() {
        Integer val = SsConfig.ENHANCER_DURATION_SECONDS.get();
        return (val != null ? val : 60) * 20;
    }

    static double maxBuff() {
        Double val = SsConfig.ENHANCER_MAX_BUFF.get();
        return val != null ? val : 0.5;
    }

    static double recoveryBuff() {
        Double val = SsConfig.ENHANCER_RECOVERY_BUFF.get();
        return val != null ? val : 0.5;
    }

    // Only call from SERVER side (item use, login event)
    public static boolean canBridge(ServerPlayer player) {
        probe(); // Server-side only
        return attrMax != null || attrRecovery != null;
    }

    public static void start(ServerPlayer player) {
        probe();
        boolean applied = false;

        if (attrMax != null) {
            AttributeInstance ai = player.getAttribute(attrMax);
            if (ai != null) {
                ai.removeModifier(MOD_MAX_ID);
                ai.addTransientModifier(new AttributeModifier(MOD_MAX_ID, "staminasurge.stamina_max", maxBuff(), AttributeModifier.Operation.MULTIPLY_TOTAL));
                applied = true;
            }
        }
        if (attrRecovery != null) {
            AttributeInstance ai = player.getAttribute(attrRecovery);
            if (ai != null) {
                ai.removeModifier(MOD_RECOVERY_ID);
                ai.addTransientModifier(new AttributeModifier(MOD_RECOVERY_ID, "staminasurge.stamina_recovery", recoveryBuff(), AttributeModifier.Operation.MULTIPLY_TOTAL));
                applied = true;
            }
        }

        if (!applied) {
            StaminaSurge.LOGGER.warn("[StaminaSurge] Enhancer injected but ParCool attributes not found -- buff skipped (mod stays safe)");
            return;
        }

        player.addEffect(new MobEffectInstance(EffectRegistry.ENHANCED.get(), durationTicks(), 0, false, true, true));
        MinecraftServer server = player.server;
        if (server == null) return;

        long expiryTick = server.getTickCount() + durationTicks();
        EXPIRY.put(player.getUUID(), expiryTick);
        player.getPersistentData().putLong(PERSIST_KEY, expiryTick);
        StaminaSurge.LOGGER.debug("[StaminaSurge] Enhancer buff applied to {} for {}s", player.getName().getString(), durationTicks() / 20);
    }

    public static void onPlayerLogin(ServerPlayer player) {
        CompoundTag persistentData = player.getPersistentData();
        long expiryTick = persistentData.getLong(PERSIST_KEY);
        if (expiryTick > 0) {
            MinecraftServer server = player.server;
            if (server != null && server.getTickCount() >= expiryTick) {
                removeModifiers(player);
                persistentData.remove(PERSIST_KEY);
            }
        }
    }

    public static void tick(MinecraftServer server) {
        if (EXPIRY.isEmpty()) return;
        long now = server.getTickCount();
        Iterator<Map.Entry<UUID, Long>> it = EXPIRY.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Long> e = it.next();
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p == null) {
                it.remove();
                continue;
            }
            if (now < e.getValue()) continue;
            removeModifiers(p);
            it.remove();
        }
    }

    private static void removeModifiers(ServerPlayer player) {
        if (attrMax != null) {
            AttributeInstance ai = player.getAttribute(attrMax);
            if (ai != null) ai.removeModifier(MOD_MAX_ID);
        }
        if (attrRecovery != null) {
            AttributeInstance ai = player.getAttribute(attrRecovery);
            if (ai != null) ai.removeModifier(MOD_RECOVERY_ID);
        }
    }

    private static void probe() {
        if (probed) return;
        synchronized (EnhancerBuffScheduler.class) {
            if (probed) return;
            probed = true;
            attrMax = probeFirst("parcool:parcool.max_stamina", "parcool:max_stamina");
            attrRecovery = probeFirst("parcool:parcool.stamina_recovery", "parcool:stamina_recovery");
            if (attrMax == null && attrRecovery == null) {
                StaminaSurge.LOGGER.warn("[StaminaSurge] ParCool stamina attributes not in Forge registry -- enhancer will be inert until ParCool present");
            } else {
                StaminaSurge.LOGGER.info("[StaminaSurge] ParCool attributes locked: max={}, recovery={}", id(attrMax), id(attrRecovery));
            }
        }
    }

    private static Attribute probeFirst(String... candidates) {
        for (String c : candidates) {
            Attribute a = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(c));
            if (a != null) return a;
        }
        return null;
    }

    private static String id(Attribute a) {
        return a == null ? "(none)" : ForgeRegistries.ATTRIBUTES.getKey(a).toString();
    }
}