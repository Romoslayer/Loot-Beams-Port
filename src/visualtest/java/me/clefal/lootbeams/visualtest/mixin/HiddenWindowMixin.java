package me.clefal.lootbeams.visualtest.mixin;

import com.mojang.blaze3d.platform.Window;
import me.clefal.lootbeams.LootBeamsConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Visual test only: MC 26.4 creates the game window hidden and shows it during start-up through this method. Skipping
 * it keeps the window off the screen and out of the way (no focus steal). The game still renders, and screenshots read
 * its own framebuffer. 26.2/26.3 have no such method (require = 0). Either way the test script runs the game on an
 * invisible desktop, which is what actually keeps it off the user's screen (on NeoForge 26.4 with Vulkan this hook
 * alone was not enough).
 */
@Mixin(Window.class)
abstract class HiddenWindowMixin {
    @Inject(method = "show", at = @At("HEAD"), cancellable = true, require = 0)
    private void lootbeams$stayHidden(CallbackInfo ci) {
        LootBeamsConstants.LOGGER.info("[visualtest] game window stays hidden");
        ci.cancel();
    }
}
