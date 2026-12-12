package com.craftmayham.ah.mixin;

import com.craftmayham.ah.entity.ShadowPortalEntity;
import com.craftmayham.ah.entity.shadowself.ShadowSelf;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {

    // Prevents shadow being cast when Iris is enabled.
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void onShouldRender(
            Entity entity,
            Frustum culler,
            double camX,
            double camY,
            double camZ,
    CallbackInfoReturnable<Boolean> cir)
    {
        if (entity instanceof ShadowSelf) {
            cir.setReturnValue(false);
        }
    }


}
