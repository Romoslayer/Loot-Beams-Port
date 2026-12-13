package me.clefal.lootbeams.visualtest.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Visual test only: never capture the mouse, even when a world opens. */
@Mixin(MouseHandler.class)
abstract class NoMouseGrabMixin {
    @Inject(method = "grabMouse", at = @At("HEAD"), cancellable = true)
    private void lootbeams$neverGrab(CallbackInfo ci) {
        ci.cancel();
    }
}
