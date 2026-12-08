package io.github.zoneres;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Holds the config (loaded from config/zoneres.properties) and the cached fixed-scale maths. */
public final class ZoneResState {
    public static final Logger LOG = LoggerFactory.getLogger("ZoneRes");
    public static final ZoneConfig CONFIG = new ZoneConfig();

    private record Cache(int w, int h, FixedScale scale) {}
    private static volatile Cache cache;

    /** true while HUD/GUI is being drawn at the REAL window resolution (render thread only). */
    public static volatile boolean guiPhase = false;
    /** true when the world was already stretched to the screen this frame (so the end-of-frame blit is skipped). */
    public static volatile boolean composed = false;

    static {
        load();
    }

    private ZoneResState() {}

    private static void load() {
        try {
            Path file = FabricLoader.getInstance().getConfigDir().resolve("zoneres.properties");
            Properties p = new Properties();
            boolean existed = Files.exists(file);
            if (existed) {
                try (InputStream in = Files.newInputStream(file)) {
                    p.load(in);
                }
            }
            CONFIG.enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            CONFIG.fixedHeight = clamp(parseInt(p.getProperty("fixedHeight", "710"), 710), 120, 4320);
            CONFIG.guiAtNativeResolution = Boolean.parseBoolean(p.getProperty("nativeGui", "true"));
            CONFIG.upscaleFilter = "nearest".equalsIgnoreCase(p.getProperty("filter", "linear"))
                    ? UpscaleFilter.NEAREST : UpscaleFilter.LINEAR;
            if (!existed) {
                String text = "# ZoneRes config (restart the game after editing)\n"
                        + "# enabled: true / false\n"
                        + "enabled=true\n"
                        + "# fixedHeight: the game renders at this height, then is stretched to the window\n"
                        + "fixedHeight=710\n"
                        + "# nativeGui: true = HUD and menus in a world are drawn at the real window resolution\n"
                        + "nativeGui=true\n"
                        + "# filter: linear (smooth) or nearest (blocky)\n"
                        + "filter=linear\n";
                Files.createDirectories(file.getParent());
                Files.writeString(file, text, StandardCharsets.UTF_8);
            }
            LOG.info("Config: enabled={}, fixedHeight={}, nativeGui={}, filter={}",
                    CONFIG.enabled, CONFIG.fixedHeight, CONFIG.guiAtNativeResolution, CONFIG.upscaleFilter);
        } catch (Exception e) {
            LOG.warn("Could not read config, using defaults", e);
        }
    }

    private static int parseInt(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /** Returns the active fixed-scale for this real window size, or null if the game should render normally. */
    public static FixedScale scaleFor(int realW, int realH) {
        if (!CONFIG.enabled || CONFIG.mode != RenderMode.FIXED || realW <= 0 || realH <= 0) {
            return null;
        }
        Cache c = cache;
        if (c == null || c.w() != realW || c.h() != realH) {
            c = new Cache(realW, realH, new FixedScale(realW, realH, CONFIG));
            cache = c;
        }
        return c.scale().isActive() ? c.scale() : null;
    }

    /** OpenGL filter constant for the final stretch. */
    public static int glFilter() {
        return CONFIG.upscaleFilter == UpscaleFilter.NEAREST ? 9728 : 9729; // GL_NEAREST / GL_LINEAR
    }
}
