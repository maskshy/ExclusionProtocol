/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraftforge.network.PacketDistributor
 */
package com.staminasurge.medical;

import com.staminasurge.StaminaSurge;
import com.staminasurge.medical.bridge.StaminaBridge;
import com.staminasurge.medical.bridge.StaminaBridgeHolder;
import com.staminasurge.network.RefillRequestPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

public final class StaminaRefillScheduler {
    public static final int DEFAULT_TICKS = 60;

    private StaminaRefillScheduler() {
    }

    public static boolean canBridge(ServerPlayer player) {
        StaminaBridge bridge = StaminaBridgeHolder.bridge();
        if (!bridge.available()) {
            player.m_213846_((Component)Component.m_237113_((String)"\u00a77[EP]\u00a7c ParCool \u4f53\u529b\u6865\u672a\u63a5\u901a\uff08\u9488\u5df2\u9000\u8fd8\uff09\u00a78 \u2014 \u8bf7\u628a\u542f\u52a8 log \u91cc [EP] reflect \u884c\u56de\u4f20\u7ed9 Mask \u5b9a\u4f4d"));
            return false;
        }
        return true;
    }

    public static void start(ServerPlayer player, int ticks) {
        StaminaSurge.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), (Object)new RefillRequestPacket(ticks));
        player.m_213846_((Component)Component.m_237113_((String)"\u00a77[EP]\u00a7a \u4f53\u80fd\u9488\u6ce8\u5c05 \u2014 3 \u79d2\u5185\u56de\u6ee1\u4f53\u529b"));
    }
}