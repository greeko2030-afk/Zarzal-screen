package io.github.zoneres;

/** Screen zones, from the sharpest (centre) to the roughest (outside all boxes). */
public enum ResolutionZone {
    CENTER(1080),      // inside the small box
    INNER(720),        // between small and medium box
    OUTER(480),        // between medium and large box
    PERIPHERY(240);    // outside the large box

    public final int defaultHeight;

    ResolutionZone(int defaultHeight) {
        this.defaultHeight = defaultHeight;
    }
}
