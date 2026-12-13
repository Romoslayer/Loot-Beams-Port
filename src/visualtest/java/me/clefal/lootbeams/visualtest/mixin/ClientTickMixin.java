package me.clefal.lootbeams.visualtest.mixin;

import me.clefal.lootbeams.visualtest.VisualTest;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Visual test only: drives the scripted test once per client tick, the same way on every loader. */
@Mixin(Minecraft.class)
abstract class ClientTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void lootbeams$visualTestTick(CallbackInfo ci) {
        VisualTest.tick((Minecraft) (Object) this);
    }
}
