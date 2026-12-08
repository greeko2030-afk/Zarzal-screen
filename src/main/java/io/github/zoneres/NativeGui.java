package io.github.zoneres;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;

/**
 * After the world is drawn (small picture), stretch it to the real screen NOW, then let the
 * HUD / GUI draw on top at the real window resolution.
 */
public final class NativeGui {
    private NativeGui() {}

    public static void composeWorld() {
        if (!ZoneResState.CONFIG.guiAtNativeResolution) {
            return;
        }
        try {
            Minecraft mc = Minecraft.getInstance();
            Window window = mc.getWindow();
            RealSize real = (RealSize) (Object) window;
            int w = real.zoneres_realWidth();
            int h = real.zoneres_realHeight();
            if (ZoneResState.scaleFor(w, h) == null) {
                return; // not scaling (window already smaller than the target)
            }
            RenderTarget main = mc.getMainRenderTarget();
            main.unbindWrite();                       // draw onto the real screen
            main.setFilterMode(ZoneResState.glFilter());
            main.blitToScreen(w, h);                  // small picture -> stretched over the window
            RenderSystem.viewport(0, 0, w, h);
            ZoneResState.guiPhase = true;             // Window now reports the REAL size again
            ZoneResState.composed = true;             // skip the end-of-frame blit
        } catch (Throwable t) {
            ZoneResState.LOG.error("Native GUI failed, turning it off", t);
            ZoneResState.CONFIG.guiAtNativeResolution = false;
            ZoneResState.guiPhase = false;
            ZoneResState.composed = false;
        }
    }
}
