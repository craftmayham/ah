package com.craftmayham.ah.mixin;

import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.craftmayham.ah.entity.shadowself.ShadowSelf.MC;

@Mixin(EntityRenderer.class)
public class AvatarRendererMixin {
@Inject(method = "renderNameTag", at = @At("HEAD"), cancellable = true)
    private void onRenderLabel(Entity renderState,
                               Component component,
                               PoseStack poseStack,
                               MultiBufferSource multiBufferSource,
                               int packedLightCoords,
                               CallbackInfo ci) {
        if (ShadowSelfController.isEnabled()) {
            ci.cancel();
        }
    }
}
