package org.polyfrost.polyhitbox.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyboardHandler;
//? if >=1.21.11 {
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
//?}
import org.polyfrost.polyhitbox.PolyHitboxClient;
import org.polyfrost.polyhitbox.config.ModConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyboardHandler.class)
public class VanillaHitboxKeyMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    //? if >=1.21.11 {
    private void polyhitbox$toggle(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (action == InputConstants.PRESS) PolyHitboxClient.onPress(InputConstants.getKey(event));
    }
    //?} else {
    /*private void polyhitbox$toggle(long window, int key, int scanCode, int action, int modifiers, CallbackInfo ci) {
        if (action == InputConstants.PRESS) PolyHitboxClient.onPress(InputConstants.getKey(key, scanCode));
    }
    *///?}

    // Leave vanilla hitboxes unchanged. Reporting a handled debug action also prevents
    // releasing F3 from opening the debug overlay.
    //? if >=1.21.11 {
    @Inject(method = "handleDebugKeys(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At("HEAD"), cancellable = true)
    private void polyhitbox$suppressVanillaToggle(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.getCurrent().getEnabled() && Minecraft.getInstance().options.keyDebugShowHitboxes.matches(event)) {
            cir.setReturnValue(true);
        }
    }
    //?} else {
    /*@Inject(method = "handleDebugKeys(I)Z", at = @At("HEAD"), cancellable = true)
    private void polyhitbox$suppressVanillaToggle(int key, CallbackInfoReturnable<Boolean> cir) {
        if (ModConfig.getCurrent().getEnabled() && key == InputConstants.KEY_B) {
            cir.setReturnValue(true);
        }
    }
    *///?}
}
