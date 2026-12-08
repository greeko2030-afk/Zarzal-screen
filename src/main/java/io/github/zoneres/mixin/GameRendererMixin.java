package io.github.zoneres.mixin;

import io.github.zoneres.WorldScale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    private static final String RENDER_LEVEL = "Lnet/minecraft/client/renderer/GameRenderer;renderLevel";

    @Inject(method = "render", at = @At("HEAD"))
    private void zoneres$frameStart(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        WorldScale.beginFrame();
    }

    /** World finished: stretch it to the screen, then the HUD / GUI draw at real resolution. */
    @Inject(method = "render", at = @At(value = "INVOKE", target = RENDER_LEVEL, shift = At.Shift.AFTER))
    private void zoneres$afterWorld(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        WorldScale.compose();
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void zoneres$frameEnd(DeltaTracker deltaTracker, boolean renderLevel, CallbackInfo ci) {
        WorldScale.endFrame();
    }
}
