package com.craftmayham.ah.mixin;

import com.craftmayham.ah.ability.ShadowTravel;
import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import net.minecraft.client.CameraType;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Options.class)
public class OptionsMixin {

    // Prevents switching to third person in freecam.
    @Inject(method = "setCameraType", at = @At("HEAD"), cancellable = true)
    private void onSetPerspective(CameraType cameraType, CallbackInfo ci) {
        if (ShadowSelfController.shadowSelfEnabled) {
            ci.cancel();
        }
    }
}