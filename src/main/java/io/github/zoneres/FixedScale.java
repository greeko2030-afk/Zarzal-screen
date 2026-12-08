package io.github.zoneres;

/**
 * Maths for the fixed render-scale mode. The real window never changes size, so mouse input
 * stays correct; only the internal picture is smaller and gets stretched to the window.
 */
public final class FixedScale {
    private final int windowW, windowH;
    private final int bufferW, bufferH;
    private final float scale;

    public FixedScale(int windowW, int windowH, ZoneConfig cfg) {
        this.windowW = Math.max(1, windowW);
        this.windowH = Math.max(1, windowH);
        // Never render bigger than the window: the target is a ceiling, not a forced upscale.
        this.scale = Math.min(1.0f, Math.max(1, cfg.fixedHeight) / (float) this.windowH);
        this.bufferW = Math.max(1, Math.round(this.windowW * scale));
        this.bufferH = Math.max(1, Math.round(this.windowH * scale));
    }

    public float scale() { return scale; }
    public int bufferWidth() { return bufferW; }
    public int bufferHeight() { return bufferH; }
    public boolean isActive() { return scale < 1.0f; }

    /** Window mouse X -> position inside the low-res picture. Only needed if the GUI is drawn low-res. */
    public double toBufferX(double windowX) { return windowX * bufferW / windowW; }
    public double toBufferY(double windowY) { return windowY * bufferH / windowH; }

    /** Low-res picture position -> window position (for drawing a cursor, for example). */
    public double toWindowX(double bufferX) { return bufferX * windowW / bufferW; }
    public double toWindowY(double bufferY) { return bufferY * windowH / bufferH; }
}
