package io.github.zoneres.mixin;

import com.mojang.blaze3d.platform.Window;
import io.github.zoneres.FixedScale;
import io.github.zoneres.RealSize;
import io.github.zoneres.ZoneResState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * While the WORLD is drawn, the game thinks the framebuffer is small (e.g. 710p).
 * getGuiScale is multiplied by the same factor so width/guiScale (used for the GUI projection)
 * stays equal to the normal GUI size: layout and the "GUI Scale" option look exactly as before.
 * While the GUI is drawn natively (guiPhase) everything reports the real values.
 */
@Mixin(Window.class)
public abstract class WindowMixin implements RealSize {
    @Shadow private int framebufferWidth;
    @Shadow private int framebufferHeight;

    @Inject(method = "getWidth", at = @At("RETURN"), cancellable = true)
    private void zoneres$scaledWidth(CallbackInfoReturnable<Integer> cir) {
        if (ZoneResState.guiPhase) return;
        FixedScale s = ZoneResState.scaleFor(this.framebufferWidth, this.framebufferHeight);
        if (s != null) {
            cir.setReturnValue(s.bufferWidth());
        }
    }

    @Inject(method = "getHeight", at = @At("RETURN"), cancellable = true)
    private void zoneres$scaledHeight(CallbackInfoReturnable<Integer> cir) {
        if (ZoneResState.guiPhase) return;
        FixedScale s = ZoneResState.scaleFor(this.framebufferWidth, this.framebufferHeight);
        if (s != null) {
            cir.setReturnValue(s.bufferHeight());
        }
    }

    @Inject(method = "getGuiScale", at = @At("RETURN"), cancellable = true)
    private void zoneres$scaledGuiScale(CallbackInfoReturnable<Double> cir) {
        if (ZoneResState.guiPhase) return;
        FixedScale s = ZoneResState.scaleFor(this.framebufferWidth, this.framebufferHeight);
        if (s != null) {
            cir.setReturnValue(cir.getReturnValue() * s.scale());
        }
    }

    @Override
    public int zoneres_realWidth() {
        return this.framebufferWidth;
    }

    @Override
    public int zoneres_realHeight() {
        return this.framebufferHeight;
    }
}
