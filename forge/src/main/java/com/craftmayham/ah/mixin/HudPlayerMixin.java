package com.craftmayham.ah.mixin;


import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;


import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.craftmayham.ah.entity.shadowself.ShadowSelfController.MC;

@Mixin(Gui.class)
public class HudPlayerMixin {

    @ModifyReturnValue(
            method = "getCameraPlayer()Lnet/minecraft/world/entity/player/Player;",
            at = @At("RETURN")
    )
    private Player onGetCameraPlayer(Player original) {
        if (ShadowSelfController.isEnabled() && MC.player != null) {
            return MC.player;
        }

        return original;
    }

    @Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
    private void renderTextureOverlay(
            GuiGraphics poseStack,
            ResourceLocation texture,
            float alpha,
            CallbackInfo ci) {
        if (ShadowSelfController.isEnabled()) {
            ci.cancel();
        }
    }

}