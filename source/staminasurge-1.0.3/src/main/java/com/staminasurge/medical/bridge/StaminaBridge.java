/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerPlayer
 */
package com.staminasurge.medical.bridge;

import net.minecraft.server.level.ServerPlayer;

public interface StaminaBridge {
    public float get(ServerPlayer var1);

    public float max(ServerPlayer var1);

    public void set(ServerPlayer var1, float var2);

    public boolean available();

    default public void consume(ServerPlayer player, double amount) {
    }

    default public boolean isExhausted(ServerPlayer player) {
        return false;
    }
}