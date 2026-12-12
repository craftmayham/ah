package com.craftmayham.ah.mixin;


import com.craftmayham.ah.ability.ShadowTravel;
import com.craftmayham.ah.entity.shadowself.ShadowSelf;
import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.craftmayham.ah.entity.shadowself.ShadowSelfController.MC;


@Mixin(Minecraft.class)
public class MinecraftMixin {

        // Prevents attacks when allowInteract is disabled.
        @Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
        //~ if >1.17.1 CallbackInfo -> 'CallbackInfoReturnable<Boolean>'
        private void onDoAttack(CallbackInfoReturnable<Boolean> ci) {
            if (ShadowSelfController.isEnabled()) {
                ci.cancel();
            }
        }


        // Prevents block breaking when allowInteract is disabled.
        @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
        private void onHandleBlockBreaking(CallbackInfo ci) {
            if (ShadowSelfController.isEnabled()) {
                ci.cancel();
            }
        }

    @Inject(method = "clearLevel()V", at = @At(value = "HEAD"))
    private void onDisconnect(CallbackInfo ci) {
        ShadowSelf shadowSelf = ShadowSelfController.getFreeCamera();
        if (shadowSelf != null) {
            if (ShadowSelfController.shadowSelfEnabled) {
                ShadowSelfController.shadowSelfEnabled = false;
                shadowSelf.discard();
                if (MC.player != null) {
                    MC.setCameraEntity(MC.player);
                }
            }
        }
    }
}