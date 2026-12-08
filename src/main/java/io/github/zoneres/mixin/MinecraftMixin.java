package io.github.zoneres.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import io.github.zoneres.RealSize;
import io.github.zoneres.ZoneResState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** End of frame: stretch the small picture over the real window (unless the world was already stretched). */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow @Final private Window window;

    private static final String BLIT = "Lcom/mojang/blaze3d/pipeline/RenderTarget;blitToScreen";

    /** Pick smooth (linear) or blocky (nearest) stretching just before the blit. */
    @Inject(method = "runTick", at = @At(value = "INVOKE", target = BLIT, shift = At.Shift.BEFORE))
    private void zoneres$filter(boolean renderLevel, CallbackInfo ci) {
        RealSize real = (RealSize) (Object) this.window;
        if (ZoneResState.scaleFor(real.zoneres_realWidth(), real.zoneres_realHeight()) != null) {
            RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
            target.setFilterMode(ZoneResState.glFilter());
        }
    }

    /** blitToScreen(width, height): real window size so the small picture is stretched; 0x0 = draw nothing. */
    @ModifyArgs(method = "runTick", at = @At(value = "INVOKE", target = BLIT))
    private void zoneres$blitSize(Args args) {
        if (ZoneResState.composed) {
            ZoneResState.composed = false;
            args.set(0, 0);
            args.set(1, 0);
            return;
        }
        RealSize real = (RealSize) (Object) this.window;
        if (ZoneResState.scaleFor(real.zoneres_realWidth(), real.zoneres_realHeight()) != null) {
            args.set(0, real.zoneres_realWidth());
            args.set(1, real.zoneres_realHeight());
        }
    }
}
