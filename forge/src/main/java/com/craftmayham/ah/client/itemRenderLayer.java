package com.craftmayham.ah.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import net.threetag.palladium.client.renderer.renderlayer.AbstractPackRenderLayer;
import net.threetag.palladium.client.renderer.renderlayer.IPackRenderLayer;
import net.threetag.palladium.util.context.DataContext;

public class itemRenderLayer extends AbstractPackRenderLayer {

    private final ItemStack item;
    private final String bodyPart;
    private final boolean wingMode;
    private final float offsetX;
    private final float offsetY;
    private final float offsetZ;

    private final float rotationX;
    private final float rotationY;
    private final float rotationZ;

    private final float scaleX;
    private final float scaleY;
    private final float scaleZ;

    public itemRenderLayer(
            ItemStack item,
            String bodyPart,
            float offsetX, float offsetY, float offsetZ,
            float rotationX, float rotationY, float rotationZ,
            float scaleX, float scaleY, float scaleZ,
            boolean wingMode) {
        this.item = item;
        this.bodyPart = bodyPart.toLowerCase();

        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;

        this.rotationX = rotationX;
        this.rotationY = rotationY;
        this.rotationZ = rotationZ;

        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.scaleZ = scaleZ;

        this.wingMode = wingMode;
    }

    @Override
    public void render(
            DataContext context,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            EntityModel<Entity> parentModel,
            int packedLight,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        if (!(parentModel instanceof HumanoidModel<?> model)) {
            return;
        }

        ModelPart part = switch (this.bodyPart) {
            case "head" -> model.head;
            case "body" -> model.body;
            case "right_arm" -> model.rightArm;
            case "left_arm" -> model.leftArm;
            case "right_leg" -> model.rightLeg;
            case "left_leg" -> model.leftLeg;
            default -> null;
        };

        if (part == null || this.item.isEmpty()) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null) {
            return;
        }

        poseStack.pushPose();

        try {
            // Follow the selected body part's position and animation.
            part.translateAndRotate(poseStack);

            // Position offset (model pixels converted to world units).

            float bobbing = (float) Math.sin(ageInTicks * 0.1F) * 0.15F;


            if (!this.wingMode) {
                poseStack.translate(
                        this.offsetX / 16.0F,
                        this.offsetY / 16.0F + bobbing,
                        this.offsetZ / 16.0F
                );
            }

            if (this.wingMode) {
                float flap = Mth.sin(minecraft.level.getGameTime() * 0.3F) * 20.0F;

                for (int side : new int[]{-1, 1}) {
                    for (int i = 0; i <= 5; i++) {
                        float progress = i / 5.0F;

                        poseStack.pushPose();

                        poseStack.translate(
                                side * (0.1F + progress * 1.0F),
                                -progress * 0.15F + Mth.sin(minecraft.level.getGameTime() * 0.3F) * progress * 0.12F,
                                0.1F + progress * 0.15F
                        );

                        poseStack.mulPose(Axis.ZP.rotationDegrees(
                                -side * (progress * 75.0F + flap)
                        ));

                        poseStack.scale(
                                this.scaleX * 0.8F,
                                this.scaleY * 0.8F,
                                this.scaleZ * 0.8F
                        );

                        renderItem(minecraft, poseStack, bufferSource, packedLight);

                        poseStack.popPose();
                    }
                }
            } else {
                poseStack.mulPose(Axis.XP.rotationDegrees(this.rotationX));
                poseStack.mulPose(Axis.YP.rotationDegrees(this.rotationY));
                poseStack.mulPose(Axis.ZP.rotationDegrees(this.rotationZ));

                poseStack.scale(this.scaleX, this.scaleY, this.scaleZ);

                renderItem(minecraft, poseStack, bufferSource, packedLight);
            }
        } finally {
            poseStack.popPose();
        }
    }

    public static IPackRenderLayer parse(JsonObject json) {

        // Item
        String itemId = GsonHelper.getAsString(json, "item");
        boolean wingMode = GsonHelper.getAsBoolean(json, "wing_mode", false);
        ResourceLocation itemLocation = new ResourceLocation(itemId);

        if (!BuiltInRegistries.ITEM.containsKey(itemLocation)) {
            throw new JsonParseException("Unknown item: " + itemId);
        }

        ItemStack item = new ItemStack(
                BuiltInRegistries.ITEM.get(itemLocation)
        );

        String bodyPart = GsonHelper.getAsString(json, "body_part", "head");

        float[] offset = readVector(json, "offset", 0, 0, 0);

        float[] rotation = readVector(json, "rotation", 0, 0, 0);

        float[] scale = readVector(json, "scale", 1, 1, 1);

        return new itemRenderLayer(
                item,
                bodyPart,
                offset[0], offset[1], offset[2],
                rotation[0], rotation[1], rotation[2],
                scale[0], scale[1], scale[2],
                wingMode
        );
    }

    private static float[] readVector(
            JsonObject json,
            String key,
            float defaultX,
            float defaultY,
            float defaultZ
    ) {
        if (!json.has(key)) {
            return new float[]{defaultX, defaultY, defaultZ};
        }

        JsonArray array = GsonHelper.getAsJsonArray(json, key);

        if (array.size() != 3) {
            throw new JsonParseException(
                    "'" + key + "' must contain exactly 3 numbers"
            );
        }

        return new float[]{
                array.get(0).getAsFloat(),
                array.get(1).getAsFloat(),
                array.get(2).getAsFloat()
        };
    }

    private void renderItem(
            Minecraft minecraft,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight
    ) {
        minecraft.getItemRenderer().renderStatic(
                this.item,
                ItemDisplayContext.NONE,
                packedLight,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                bufferSource,
                minecraft.level,
                0
        );
    }
}