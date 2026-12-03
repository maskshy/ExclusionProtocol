/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package com.staminasurge.medical.bridge;

import com.staminasurge.StaminaSurge;
import com.staminasurge.medical.bridge.StaminaBridge;
import net.minecraft.server.level.ServerPlayer;

public final class NoOpStaminaBridge
implements StaminaBridge {
    public static final NoOpStaminaBridge INSTANCE = new NoOpStaminaBridge();

    private NoOpStaminaBridge() {
    }

    @Override
    public float get(ServerPlayer player) {
        return 0.0f;
    }

    @Override
    public float max(ServerPlayer player) {
        return 0.0f;
    }

    @Override
    public void set(ServerPlayer player, float value) {
    }

    @Override
    public boolean available() {
        StaminaSurge.LOGGER.warn("[EP] StaminaBridge degraded to NoOp: ParCool not detected or reflex table unresolved");
        return false;
    }
}