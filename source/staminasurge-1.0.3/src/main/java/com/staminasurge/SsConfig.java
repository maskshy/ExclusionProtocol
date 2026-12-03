/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraftforge.common.ForgeConfigSpec
 *  net.minecraftforge.common.ForgeConfigSpec$BooleanValue
 *  net.minecraftforge.common.ForgeConfigSpec$Builder
 *  net.minecraftforge.common.ForgeConfigSpec$DoubleValue
 *  net.minecraftforge.common.ForgeConfigSpec$IntValue
 */
package com.staminasurge;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SsConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.DoubleValue SPRINT_DRAIN_PER_TICK;
    public static final ForgeConfigSpec.IntValue FATIGUE_POOL_TICKS;
    public static final ForgeConfigSpec.DoubleValue FATIGUE_DRAIN;
    public static final ForgeConfigSpec.DoubleValue FATIGUE_REGEN_IDLE;
    public static final ForgeConfigSpec.DoubleValue FATIGUE_REGEN_WALK;
    public static final ForgeConfigSpec.DoubleValue FATIGUE_RELEASE_RATIO;
    public static final ForgeConfigSpec.IntValue ENHANCER_DURATION_SECONDS;
    public static final ForgeConfigSpec.DoubleValue ENHANCER_MAX_BUFF;
    public static final ForgeConfigSpec.DoubleValue ENHANCER_RECOVERY_BUFF;
    public static final ForgeConfigSpec.BooleanValue HUD_ENABLED;
    public static final ForgeConfigSpec.IntValue HUD_OFFSET_X;
    public static final ForgeConfigSpec.IntValue HUD_OFFSET_Y;
    public static final ForgeConfigSpec.IntValue HUD_WIDTH;

    private SsConfig() {
    }

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("sprint-drain");
        SPRINT_DRAIN_PER_TICK = b.comment(new String[]{"[LEGACY v0.3.x ParCool bridge - retired, keep 0]", "\u3010\u5df2\u9000\u5f79\u3011ParCool \u6865\u75de\u8dd1\u6d88\u8017\uff0c\u4fdd\u6301 0\u3002"}).defineInRange("perTick", 0.0, 0.0, 100.0);
        b.pop();
        b.push("fatigue");
        FATIGUE_POOL_TICKS = b.comment(new String[]{"Stamina pool cap in ticks. 400 = 20s of full sprint. 0 disables the whole system.", "\u4f53\u529b\u6c60\u4e0a\u9650\uff08tick\uFF09\u3002400=\u6ee1\u6c60\u75de\u8dd1 20 \u79d2\u30020=\u5173\u95ed\u6574\u4e2a\u4f53\u529b\u7cfb\u7edf\u3002"}).defineInRange("poolTicks", 400, 0, 20000);
        FATIGUE_DRAIN = b.comment(new String[]{"Stamina drained per tick while sprinting. 1.0 empties 400-pool in 20s. Halved during enhancer.", "\u75de\u8dd1\u6bcf tick \u6d88\u8017\u3002400 \u6c60+1.0=20 \u79d2\u8017\u7a7a\u3002\u5f3a\u5316\u671f\u81ea\u52a8\u51cf\u534a\u3002"}).defineInRange("drain", 1.0, 0.0, 100.0);
        FATIGUE_REGEN_IDLE = b.comment(new String[]{"Stamina regenerated per tick while standing still. 1.6 = full in 12.5s.", "\u7ad9\u7acb\u6bcf tick \u6062\u590d\u30021.6=12.5 \u79d2\u56de\u6ee1\u3002"}).defineInRange("regenIdle", 1.6, 0.0, 100.0);
        FATIGUE_REGEN_WALK = b.comment(new String[]{"Stamina regenerated per tick while walking. 0.5 = full in 40s.", "\u884c\u8d70\u6bcf tick \u6062\u590d\u30020.5=40 \u79d2\u8d70\u56de\u6ee1\u3002"}).defineInRange("regenWalk", 0.5, 0.0, 100.0);
        FATIGUE_RELEASE_RATIO = b.comment(new String[]{"Pool fraction required to lift exhaustion sprint-lock (0~1).", "\u529b\u7aed\u89e3\u9501\u6bd4\u4f8b\u3002\u6c60\u56de\u5230\u6b64\u6bd4\u4f8b\u624d\u89e3\u9664\u75de\u8dd1\u9501\u3002"}).defineInRange("releaseRatio", 0.25, 0.0, 1.0);
        b.pop();
        b.push("enhancer");
        ENHANCER_DURATION_SECONDS = b.comment(new String[]{"Enhancer buff duration in seconds.", "\u5f3a\u5316\u9488 buff \u65f6\u957f\uff08\u79d2\uFF09\u3002"}).defineInRange("durationSeconds", 60, 0, 3600);
        ENHANCER_MAX_BUFF = b.comment(new String[]{"Max-stamina bonus (MULTIPLY_TOTAL fraction, 0.5 = +50%).", "\u4f53\u529b\u4e0a\u9650\u52a0\u6210\uff08\u6bd4\u4f8b\uff0c0.5=+50%\uFF09\u3002"}).defineInRange("maxBuff", 0.5, -1.0, 10.0);
        ENHANCER_RECOVERY_BUFF = b.comment(new String[]{"Recovery-speed bonus (0.5 = +50%).", "\u6062\u590d\u901f\u5ea6\u52a0\u6210\uff080.5=+50%\uFF09\u3002"}).defineInRange("recoveryBuff", 0.5, -1.0, 10.0);
        b.pop();
        b.push("hud");
        HUD_ENABLED = b.comment(new String[]{"Master switch for the custom stamina bar HUD (replaces ParCool's native bar).", "\u81ea\u7ed8\u4f53\u529b\u6761 HUD \u603b\u5f00\u5173\uff08B \u6848\uff1a\u53d6\u4ee3 ParCool \u539f\u751f\u6761\uFF09\u3002"}).define("enabled", true);
        HUD_OFFSET_X = b.comment(new String[]{"Horizontal offset in pixels (positive = right). Default centered above hotbar.", "\u6c34\u5e73\u504f\u79fb\uff08px\uFF0c\u6b63=\u53f3\u79fb\u3002\u9ed8\u8ba4 hotbar \u4e0a\u65b9\u5c45\u4e2d\u3002"}).defineInRange("offsetX", 0, -200, 200);
        HUD_OFFSET_Y = b.comment(new String[]{"Vertical offset in pixels (positive = down). Default sits above the health row.", "\u5782\u76f4\u504f\u79fb\uff08px\uFF0c\u6b63=\u4e0b\u79fb\u3009\u3002\u9ed8\u8ba4\u4f4d\u4e8e\u8840\u5fc3\u6392\u4e0a\u65b9\u3002"}).defineInRange("offsetY", 0, -200, 200);
        HUD_WIDTH = b.comment(new String[]{"Bar width in pixels. 182 = hotbar width.", "\u6761\u5bbd\uff08px\uFF09\u3002182=\u4e0e hotbar \u540c\u5bbd\u3002"}).defineInRange("width", 182, 40, 364);
        b.pop();
        SPEC = b.build();
    }
}