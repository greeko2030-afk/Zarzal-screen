package io.github.zoneres.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import io.github.zoneres.ZoneResState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * While the world is drawn, any "full window" viewport is shrunk to the small sub-rectangle,
 * so no part of the game can accidentally draw at full size.
 */
@Mixin(GlStateManager.class)
public abstract class GlStateManagerMixin {
    @ModifyVariable(method = "_viewport", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private static int zoneres$viewportWidth(int width) {
        return ZoneResState.worldPhase && width == ZoneResState.fullW ? ZoneResState.subW : width;
    }

    @ModifyVariable(method = "_viewport", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private static int zoneres$viewportHeight(int height) {
        return ZoneResState.worldPhase && height == ZoneResState.fullH ? ZoneResState.subH : height;
    }
}
