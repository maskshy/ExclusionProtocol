/*
 * Stamina Surge - Client Executor
 * Fixed: per-player refill state, removed unused field, thread-safe
 */
package com.staminasurge.client;

import com.staminasurge.SsConfig;
import com.staminasurge.StaminaSurge;
import com.staminasurge.medical.EffectRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraftforge.event.TickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientExecutor {
    // Per-player refill state to avoid cross-player leakage
    private static final Map<UUID, RefillState> REFILL_STATES = new ConcurrentHashMap<>();

    private ClientExecutor() {}

    private static class RefillState {
        final int totalTicks;
        int remainingTicks;
        final double fromValue;
        final double maxValue;

        RefillState(int totalTicks, double fromValue, double maxValue) {
            this.totalTicks = totalTicks;
            this.remainingTicks = totalTicks;
            this.fromValue = fromValue;
            this.maxValue = maxValue;
        }
    }

    public static void startRefill(int ticks) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null) return;

        if (!ClientStaminaBridge.available()) {
            StaminaSurge.LOGGER.warn("[EP] refill skipped: client bridge unavailable");
            return;
        }

        double max = ClientStaminaBridge.max(p);
        if (max <= 0.0) return;

        double from = Math.max(0.0, ClientStaminaBridge.value(p));
        REFILL_STATES.put(p.getUUID(), new RefillState(ticks, from, max));
    }

    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.isPaused()) return;

        UUID uuid = p.getUUID();
        RefillState state = REFILL_STATES.get(uuid);
        if (state != null && state.remainingTicks > 0) {
            double target = state.maxValue - (state.maxValue - state.fromValue) * ((double) state.remainingTicks / (double) state.totalTicks);
            ClientStaminaBridge.setValue(p, target);
            if (--state.remainingTicks == 0) {
                p.displayClientMessage(Component.literal("\u00a77[EP]\u00a7a \u4f53\u529b\u5df2\u56de\u6ee1"), false);
                REFILL_STATES.remove(uuid);
            }
        }

        // Stamina drain while sprinting
        Integer poolTicksObj = SsConfig.FATIGUE_POOL_TICKS.get();
        if (poolTicksObj == null) return;
        int pool = poolTicksObj.intValue();
        if (pool <= 0) return;

        if (!ClientStaminaBridge.available()) return;
        if (p.isPassenger() || !p.isAlive()) return;

        double max = ClientStaminaBridge.max(p);
        if (max <= 0.0) return;

        boolean enhanced = p.hasEffect(EffectRegistry.ENHANCED.get());
        Double drainObj = SsConfig.FATIGUE_DRAIN.get();
        if (drainObj == null) return;
        double perTick = drainObj * max / (double) pool;
        if (enhanced) perTick *= 0.5;

        ClientStaminaBridge.consume(p, perTick);
    }
}