/*
 * Stamina Surge - ParCool Config Helper
 * Fixed: non-intrusive, only writes default config if missing, no runtime modification of user settings
 */
package com.staminasurge.client;

import com.electronwill.nightconfig.core.Config;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import com.staminasurge.StaminaSurge;
import java.io.BufferedWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import net.minecraftforge.fml.loading.FMLPaths;

public final class ParCoolConfigPatch {
    private static final String CONFIG_NAME = "parcool-client.toml";
    private static final String HUD_KEY = "hud.stamina_hud_type";
    private static final String HUD_VALUE_HIDDEN = "Hide";

    private ParCoolConfigPatch() {}

    public static void apply() {
        try {
            Path configPath = FMLPaths.CONFIGDIR.get().resolve(CONFIG_NAME);
            if (!Files.exists(configPath)) {
                writeFreshSkeleton(configPath);
                StaminaSurge.LOGGER.info("[EP] ParCool config skeleton written (HUD=Hide preemptive)");
            } else {
                // Only read and verify, don't modify user config at runtime
                try (Reader reader = Files.newBufferedReader(configPath)) {
                    Config cfg = new TomlParser().parse(reader);
                    String current = cfg.getOrElse(HUD_KEY, "");
                    if (!HUD_VALUE_HIDDEN.equals(current)) {
                        StaminaSurge.LOGGER.warn("[EP] ParCool HUD not set to 'Hide' (current: '{}') -- dual bar overlap may occur. Set hud.stamina_hud_type=Hide in {}.", current, CONFIG_NAME);
                    } else {
                        StaminaSurge.LOGGER.info("[EP] ParCool HUD already hidden (config OK)");
                    }
                }
            }
        } catch (Throwable t) {
            StaminaSurge.LOGGER.warn("[EP] ParCool config check skipped (non-fatal): {}", t.toString());
        }
    }

    private static void writeFreshSkeleton(Path path) throws Exception {
        Config cfg = Config.inMemory();
        Config hud = cfg.createSubConfig();
        cfg.set("hud", hud);
        hud.set("stamina_hud_type", HUD_VALUE_HIDDEN);
        hud.set("hud_offset_h", 0);
        hud.set("hud_offset_v", 0);
        try (Writer w = Files.newBufferedWriter(path, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            new TomlWriter().write(cfg, w);
        }
    }
}