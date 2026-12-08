package io.github.zoneres;

/** Box sizes are fractions (0-1) of the screen. Defaults are measured from the reference picture. */
public class ZoneConfig {
    public boolean enabled = true;

    // ---- Fixed render scale mode ----
    public RenderMode mode = RenderMode.FIXED;
    /** The game renders at this height; the picture is then stretched to the real window. */
    public int fixedHeight = 710;
    public UpscaleFilter upscaleFilter = UpscaleFilter.LINEAR;
    /**
     * true  = menus/HUD are drawn at the real window resolution (stay sharp, follow the in-game GUI Scale option).
     * false = menus/HUD are drawn inside the low-res picture too (mouse is converted by FixedScale).
     */
    public boolean guiAtNativeResolution = true;

    // Large box (outer edge of the 480p ring)
    public float largeW = 0.85f, largeH = 0.75f;
    // Medium box (outer edge of the 720p ring)
    public float mediumW = 0.70f, mediumH = 0.44f;
    // Small box (the 1080p centre)
    public float smallW = 0.52f, smallH = 0.16f;

    // Vertical resolution per zone
    public int centerHeight = 1080;
    public int innerHeight = 720;
    public int outerHeight = 480;
    public int peripheryHeight = 240;

    // Soft edge between zones, in screen pixels, so borders do not look like hard steps
    public int blendPixels = 24;

    public int heightFor(ResolutionZone z) {
        return switch (z) {
            case CENTER -> centerHeight;
            case INNER -> innerHeight;
            case OUTER -> outerHeight;
            case PERIPHERY -> peripheryHeight;
        };
    }
}
