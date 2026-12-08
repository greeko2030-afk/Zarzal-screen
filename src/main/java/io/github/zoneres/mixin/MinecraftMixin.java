package io.github.zoneres.mixin;

import io.github.zoneres.ZoneResState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** The end-of-frame blit would paint the small main target over the finished screen, so it is skipped. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    private static final String BLIT = "Lcom/mojang/blaze3d/pipeline/RenderTarget;blitToScreen";

    /** blitToScreen(width, height): a 0 x 0 viewport draws nothing. */
    @ModifyArgs(method = "runTick", at = @At(value = "INVOKE", target = BLIT))
    private void zoneres$skipBlit(Args args) {
        if (ZoneResState.composed) {
            ZoneResState.composed = false;
            args.set(0, 0);
            args.set(1, 0);
        }
    }
}
