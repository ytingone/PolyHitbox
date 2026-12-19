package org.polyfrost.polyhitbox.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.MouseHandler;
//? if >=1.21.11
import net.minecraft.client.input.MouseButtonInfo;
import org.polyfrost.polyhitbox.PolyHitboxClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseButtonMixin {
    //? if >=1.21.11 {
    @Inject(method = "onButton", at = @At("HEAD"))
    private void polyhitbox$toggle(long window, MouseButtonInfo event, int action, CallbackInfo ci) {
        int button = event.button();
    //?} else {
    /*@Inject(method = "onPress", at = @At("HEAD"))
    private void polyhitbox$toggle(long window, int button, int action, int modifiers, CallbackInfo ci) {
    *///?}
        if (action == InputConstants.PRESS) PolyHitboxClient.onPress(InputConstants.Type.MOUSE.getOrCreate(button));
    }
}
