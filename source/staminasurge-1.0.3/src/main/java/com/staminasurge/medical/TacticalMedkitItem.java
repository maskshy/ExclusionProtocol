/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResultHolder
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.ItemUtils
 *  net.minecraft.world.item.UseAnim
 *  net.minecraft.world.level.Level
 */
package com.staminasurge.medical;

import com.staminasurge.medical.HpRefillScheduler;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class TacticalMedkitItem
extends Item {
    public static final int USE_TICKS = 40;

    public TacticalMedkitItem(Item.Properties properties) {
        super(properties);
    }

    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        return ItemUtils.m_150959_((Level)level, (Player)player, (InteractionHand)hand);
    }

    public int m_8105_(ItemStack stack) {
        return 40;
    }

    public UseAnim m_6164_(ItemStack stack) {
        return UseAnim.EAT;
    }

    public ItemStack m_5922_(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.f_46443_ && entity instanceof ServerPlayer) {
            ServerPlayer sp = (ServerPlayer)entity;
            if (!sp.m_150110_().f_35937_) {
                stack.m_41774_(1);
            }
            HpRefillScheduler.start(sp);
            sp.m_213846_((Component)Component.m_237113_((String)"\u00a77[EP]\u00a7a \u6218\u672f\u533b\u7597\u7bb1 \u2014 3 \u79d2\u5185\u56de\u590d 12 HP"));
        }
        return stack;
    }
}