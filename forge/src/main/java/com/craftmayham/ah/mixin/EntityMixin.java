package com.craftmayham.ah.mixin;

import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.craftmayham.ah.entity.shadowself.ShadowSelfController.MC;


@Mixin(Entity.class)
public class EntityMixin {


    @Inject(method = "getViewXRot", at = @At("HEAD"), cancellable = true)
    protected void onGetViewXRot(float partialTick, CallbackInfoReturnable<Float> cir) {
        // No-op
    }

    // Makes mouse input rotate the FreeCamera.
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void onChangeLookDirection(double rotation, double pitch, CallbackInfo ci) {
        if (ShadowSelfController.isEnabled() && freecam$this() == MC.player && ShadowSelfController.getFreeCamera() != null) {
            ShadowSelfController.getFreeCamera().turn(rotation, pitch);
            ci.cancel();
        }
    }

    // Prevents FreeCamera from pushing/getting pushed by entities.
    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void onPushAwayFrom(Entity entity, CallbackInfo ci) {
        if (ShadowSelfController.isEnabled() && (entity == ShadowSelfController.getFreeCamera() || freecam$this() == ShadowSelfController.getFreeCamera())) {
            ci.cancel();
        }
    }

   /* // Freezes the player's position if freezePlayer is enabled.
    @Inject(method = "setDeltaMovement(DDD)V", at = @At("HEAD"), cancellable = true)
    private void onSetVelocity(CallbackInfo ci) {
        if (ShadowTravel.isEnabled()) {
            ci.cancel();
        }
    }
    */
    // Freezes the player's position if freezePlayer is enabled.

    @Inject(method = "moveRelative", at = @At("HEAD"), cancellable = true)
    private void onUpdateVelocity(CallbackInfo ci) {
        if (freecam$shouldFreeze()) {
            ci.cancel();
        }
    }

    /*
    // Freezes the player's position if freezePlayer is enabled.
    @Inject(method = "setPos(DDD)V", at = @At("HEAD"), cancellable = true)
    private void onSetPosition(CallbackInfo ci) {
        if (freecam$shouldFreeze()) {
            ci.cancel();
        }
    }

    // Freezes the player's position if freezePlayer is enabled.
    @Inject(method = "setPosRaw", at = @At("HEAD"), cancellable = true)
    private void onSetPos(CallbackInfo ci) {
        if (freecam$shouldFreeze()) {
            ci.cancel();
        }
    }

    */
    @Unique
    private Entity freecam$this() {
        return (Entity) (Object) this;
    }

    @Unique
    private boolean freecam$shouldFreeze() {
        return ShadowSelfController.isEnabled()
                && freecam$this() == MC.player;
    }


}