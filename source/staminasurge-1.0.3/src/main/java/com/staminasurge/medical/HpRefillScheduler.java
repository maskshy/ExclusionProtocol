/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.server.level.ServerPlayer
 */
package com.staminasurge.medical;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class HpRefillScheduler {
    public static final int TICKS = 60;
    public static final float AMOUNT = 12.0f;
    private static final Map<UUID, Active> ACTIVE = new HashMap<UUID, Active>();

    private HpRefillScheduler() {
    }

    public static boolean start(ServerPlayer sp) {
        ACTIVE.put(sp.m_20148_(), new Active(60, 0.2f));
        return true;
    }

    public static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Active>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Active> e = it.next();
            ServerPlayer sp = server.m_6846_().m_11259_(e.getKey());
            Active a = e.getValue();
            if (sp == null || sp.m_21224_()) {
                it.remove();
                continue;
            }
            sp.m_5634_(a.perTick);
            --a.remaining;
            if (a.remaining > 0 && !(sp.m_21223_() >= sp.m_21233_())) continue;
            it.remove();
        }
    }

    private static final class Active {
        int remaining;
        final float perTick;

        Active(int remaining, float perTick) {
            this.remaining = remaining;
            this.perTick = perTick;
        }
    }
}