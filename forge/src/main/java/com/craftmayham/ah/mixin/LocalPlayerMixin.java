package com.craftmayham.ah.mixin;
import com.craftmayham.ah.ability.ShadowTravel;
import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


import static com.craftmayham.ah.entity.shadowself.ShadowSelfController.MC;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends EntityMixin {

    // Needed for Baritone compatibility.
    @Inject(method = "isControlledCamera", at = @At("HEAD"), cancellable = true)
    private void onIsCamera(CallbackInfoReturnable<Boolean> cir) {
        if (ShadowSelfController.isEnabled() && freecam$this() == MC.player) {
            cir.setReturnValue(true);
        }
    }

    // Makes rotation depend upon FreeCamera rather than the player.
    @Override
    protected void onGetViewXRot(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (freecam$useFreecamRotation()) {
            cir.setReturnValue(ShadowSelfController.getFreeCamera().getViewXRot(partialTick));
        }
    }

    // Makes rotation depend upon FreeCamera rather than the player.
    @Inject(method = "getViewYRot", at = @At("HEAD"), cancellable = true)
    private void onGetViewYRot(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (freecam$useFreecamRotation()) {
            cir.setReturnValue(ShadowSelfController.getFreeCamera().getViewYRot(partialTick));
        }
    }

    @Unique
    private boolean freecam$useFreecamRotation() {
        return ShadowSelfController.isEnabled()
                && freecam$this() == MC.player
                && ShadowSelfController.getFreeCamera() != null;
    }

    @Unique
    private LocalPlayer freecam$this() {
        return (LocalPlayer) (Object) this;
    }
}