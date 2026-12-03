/*
 * Stamina Surge - Custom Stamina HUD Overlay
 * Fixed: proper 1/4 scaling, dynamic Y position above health bar, cleaner rendering
 */
package com.staminasurge.client;

import com.staminasurge.SsConfig;
import com.staminasurge.client.ClientStaminaBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public class StaminaHudOverlay implements IGuiOverlay {
    private static final int BORDER = 1;
    private static final int BASE_BAR_HEIGHT = 5;
    private static final double SCALE = 0.25; // 1/4 size
    private static final int COLOR_BORDER = 0xFF7F7F7F;       // Gray border
    private static final int COLOR_BORDER_WARN = 0xFFFFD700;  // Gold warning border
    private static final int COLOR_BG = 0x88000000;           // Semi-transparent black
    private static final int COLOR_FILL_HI = 0xFF4CAF50;      // Green
    private static final int COLOR_FILL_MID = 0xFFFFC107;     // Amber
    private static final int COLOR_FILL_LOW = 0xFFF44336;     // Red

    @Override
    public void render(ForgeGui gui, GuiGraphics gg, float partialTick, int screenW, int screenH) {
        if (!SsConfig.HUD_ENABLED.get()) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui || mc.screen != null) return;

        if (!gui.shouldDrawSurvivalElements()) return;
        if (!ClientStaminaBridge.available()) return;

        double max = ClientStaminaBridge.max(p);
        double val = ClientStaminaBridge.value(p);
        if (max <= 0.0 || val < 0.0) return;

        float ratio = Mth.clamp((float) (val / max), 0.0f, 1.0f);
        boolean exhausted = ClientStaminaBridge.exhausted(p);

        // 1/4 scale: width and height both quartered
        int baseWidth = SsConfig.HUD_WIDTH.get();
        int w = Math.max(1, (int) Math.round(baseWidth * SCALE));
        int barH = Math.max(1, (int) Math.round(BASE_BAR_HEIGHT * SCALE));
        int totalH = barH + BORDER * 2;

        // Position: centered horizontally above hotbar, vertically above health row
        int x1 = screenW / 2 - w / 2 + SsConfig.HUD_OFFSET_X.get();
        // Health bar is at screenH - 39 (vanilla), we go above it with some padding
        int y1 = screenH - 39 - 10 - totalH + SsConfig.HUD_OFFSET_Y.get();
        int x2 = x1 + w;
        int y2 = y1 + totalH;

        int borderColor = exhausted ? COLOR_BORDER_WARN : COLOR_BORDER;
        int fillColor = ratio < 0.2f ? COLOR_FILL_LOW : (ratio < 0.5f ? COLOR_FILL_MID : COLOR_FILL_HI);

        // Background
        gg.fill(x1, y1, x2, y2, COLOR_BG);
        // Borders
        gg.fill(x1, y1, x2, y1 + BORDER, borderColor);           // Top
        gg.fill(x1, y2 - BORDER, x2, y2, borderColor);           // Bottom
        gg.fill(x1, y1, x1 + BORDER, y2, borderColor);           // Left
        gg.fill(x2 - BORDER, y1, x2, y2, borderColor);           // Right

        // Fill
        if (ratio > 0.0f) {
            int fillW = (int) ((w - BORDER * 2) * ratio);
            int fill = fillColor;
            if (exhausted && p.tickCount / 6 % 2 == 0) {
                fill = fillColor & 0xFFFFFF | 0x66FF0000; // Pulse red when exhausted
            }
            gg.fill(x1 + BORDER, y1 + BORDER, x1 + BORDER + fillW, y2 - BORDER, fill);
        }
    }
}