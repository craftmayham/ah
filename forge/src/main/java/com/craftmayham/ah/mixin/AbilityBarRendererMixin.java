package com.craftmayham.ah.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.threetag.palladium.client.screen.AbilityBarRenderer;
import net.threetag.palladium.power.SuperpowerUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AbilityBarRenderer.class)
public class AbilityBarRendererMixin {

    @ModifyConstant(
            method = "renderAbilitiesBackground",
            constant = @Constant(intValue = 5),
            remap = false
    )
    private static int changeSlotCount(int original) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.level().isClientSide() && (SuperpowerUtil.getSuperpowerIds(player).stream()
                .anyMatch(id -> id.getNamespace().equals("ah")))) {
            return 3;
        }
        return original;
    }

    @ModifyConstant(
            method = "renderAbilitiesOverlay",
            constant = @Constant(intValue = 5),
            remap = false
    )
    private static int changeSlott(int original) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.level().isClientSide() && (SuperpowerUtil.getSuperpowerIds(player).stream()
                .anyMatch(id -> id.getNamespace().equals("ah")))) {
            return 3;
        }
        return original;
    }

    @ModifyArg(
            method = "render",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/threetag/palladium/client/screen/AbilityBarRenderer;translateAbilitiesBackground(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/platform/Window;Lnet/threetag/palladium/client/screen/AbilityBarRenderer$Position;IIIZ)V"
            ),
            index = 5
    )
    private int changeAbilitiesHeight(int original) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.level().isClientSide() && (SuperpowerUtil.getSuperpowerIds(player).stream()
                .anyMatch(id -> id.getNamespace().equals("ah")))) {
            return 68;
        }
        return original;
    }



}