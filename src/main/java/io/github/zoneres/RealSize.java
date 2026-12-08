package io.github.zoneres;

/** Implemented onto Window by WindowMixin, so other mixins can read the real window framebuffer size. */
public interface RealSize {
    int zoneres_realWidth();
    int zoneres_realHeight();
}
