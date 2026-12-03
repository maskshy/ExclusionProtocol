/*
 * Decompiled with CFR 0.152.
 */
package com.staminasurge.medical.bridge;

import com.staminasurge.medical.bridge.NoOpStaminaBridge;
import com.staminasurge.medical.bridge.ParCoolStaminaBridge;
import com.staminasurge.medical.bridge.StaminaBridge;

public final class StaminaBridgeHolder {
    private static volatile StaminaBridge active;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static StaminaBridge bridge() {
        if (active != null) {
            return active;
        }
        Class<StaminaBridgeHolder> clazz = StaminaBridgeHolder.class;
        synchronized (StaminaBridgeHolder.class) {
            if (active == null) {
                ParCoolStaminaBridge pc = new ParCoolStaminaBridge();
                active = pc.available() ? pc : NoOpStaminaBridge.INSTANCE;
            }
            // ** MonitorExit[var0] (shouldn't be in output)
            return active;
        }
    }
}