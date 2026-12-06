package io.github.zoneres;

/** Pure maths (no Minecraft classes), so it works unchanged on 1.21.x and 26.x. */
public final class ZoneLayout {
    public final int screenW, screenH;
    /** Each rect is {x0, y0, x1, y1} in screen pixels. */
    public final int[] small, medium, large;
    private final ZoneConfig cfg;

    public ZoneLayout(int screenW, int screenH, ZoneConfig cfg) {
        this.screenW = screenW;
        this.screenH = screenH;
        this.cfg = cfg;
        this.small = centred(cfg.smallW, cfg.smallH);
        this.medium = centred(cfg.mediumW, cfg.mediumH);
        this.large = centred(cfg.largeW, cfg.largeH);
    }

    private int[] centred(float fw, float fh) {
        int w = Math.round(screenW * fw), h = Math.round(screenH * fh);
        int x0 = (screenW - w) / 2, y0 = (screenH - h) / 2;
        return new int[]{x0, y0, x0 + w, y0 + h};
    }

    private static boolean inside(int[] r, int x, int y) {
        return x >= r[0] && x < r[2] && y >= r[1] && y < r[3];
    }

    public ResolutionZone zoneAt(int x, int y) {
        if (inside(small, x, y)) return ResolutionZone.CENTER;
        if (inside(medium, x, y)) return ResolutionZone.INNER;
        if (inside(large, x, y)) return ResolutionZone.OUTER;
        return ResolutionZone.PERIPHERY;
    }

    /** Scale (0-1] relative to the native screen. Never upscales above native. */
    public float scaleFor(ResolutionZone z) {
        return Math.min(1.0f, cfg.heightFor(z) / (float) screenH);
    }

    /** {width, height} of the buffer this zone should be rendered into. */
    public int[] bufferSize(ResolutionZone z) {
        float s = scaleFor(z);
        return new int[]{Math.max(1, Math.round(screenW * s)), Math.max(1, Math.round(screenH * s))};
    }

    /** 0 = fully this zone, 1 = fully the next sharper zone; used for the soft edge. */
    public float blendToward(int x, int y, int[] sharperRect) {
        int dx = Math.max(Math.max(sharperRect[0] - x, 0), x - (sharperRect[2] - 1));
        int dy = Math.max(Math.max(sharperRect[1] - y, 0), y - (sharperRect[3] - 1));
        float dist = (float) Math.sqrt((double) dx * dx + (double) dy * dy);
        if (cfg.blendPixels <= 0) return dist == 0 ? 1f : 0f;
        return Math.max(0f, 1f - dist / cfg.blendPixels);
    }
}
