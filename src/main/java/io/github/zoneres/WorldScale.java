package io.github.zoneres;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;

/**
 * How it works (no framebuffer is resized, the Window never lies about its size):
 *
 * 1. frame start : the main render target is told its "view" is only the lower-left sub-rectangle
 *                  (e.g. 710p). Every viewport call for the world is shrunk to that rectangle.
 * 2. world done  : that sub-rectangle is stretched over the whole real screen. Because the stretch
 *                  goes straight to the screen, the HUD / GUI that is drawn afterwards is at the REAL
 *                  window resolution, with the normal GUI Scale, and mouse maths is untouched.
 * 3. frame end   : the usual end-of-frame blit is skipped (it would overwrite the HUD).
 */
public final class WorldScale {
    private WorldScale() {}

    public static void beginFrame() {
        ZoneResState.worldPhase = false;
        ZoneResState.composed = false;
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return; // menus without a world are drawn normally, at full resolution
            }
            RenderTarget main = mc.getMainRenderTarget();
            FixedScale s = ZoneResState.scaleFor(main.width, main.height);
            if (s == null) {
                return;
            }
            ZoneResState.fullW = main.width;
            ZoneResState.fullH = main.height;
            ZoneResState.subW = s.bufferWidth();
            ZoneResState.subH = s.bufferHeight();
            main.viewWidth = ZoneResState.subW;
            main.viewHeight = ZoneResState.subH;
            ZoneResState.worldPhase = true;
            RenderSystem.viewport(0, 0, ZoneResState.subW, ZoneResState.subH);
        } catch (Throwable t) {
            fail(t);
        }
    }

    /** Called right after the world is drawn (and as a fallback at the end of the frame). */
    public static void compose() {
        if (!ZoneResState.worldPhase) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        RenderTarget main = mc.getMainRenderTarget();
        try {
            ZoneResState.worldPhase = false;          // viewport calls are no longer rewritten
            main.unbindWrite();                       // from now on we draw on the real screen
            main.setFilterMode(ZoneResState.glFilter());
            // viewWidth/viewHeight are still the small size, so the texture coordinates of this
            // blit cover only the sub-rectangle: it gets stretched over the whole window.
            main.blitToScreen(ZoneResState.fullW, ZoneResState.fullH);
            main.setFilterMode(9728);                 // back to GL_NEAREST for other users of this target
            ZoneResState.composed = true;
        } catch (Throwable t) {
            fail(t);
        } finally {
            main.viewWidth = main.width;
            main.viewHeight = main.height;
            RenderSystem.viewport(0, 0, ZoneResState.fullW, ZoneResState.fullH);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
        }
    }

    public static void endFrame() {
        if (ZoneResState.worldPhase) {
            compose(); // the world pass never ran this frame; still stretch what was drawn
        }
    }

    private static void fail(Throwable t) {
        ZoneResState.LOG.error("ZoneRes render hook failed, switching it off", t);
        ZoneResState.CONFIG.enabled = false;
        ZoneResState.worldPhase = false;
        ZoneResState.composed = false;
        try {
            RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
            main.viewWidth = main.width;
            main.viewHeight = main.height;
        } catch (Throwable ignored) {
            // nothing else we can do
        }
    }
}
