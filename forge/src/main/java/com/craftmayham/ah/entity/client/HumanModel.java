package com.craftmayham.ah.entity.client;

import com.craftmayham.ah.entity.BruiserCriminalEntity;
import com.craftmayham.ah.entity.CriminalEntity;
import com.craftmayham.ah.entity.HumanEntity;
import com.craftmayham.ah.entity.ManiacCriminalEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.threetag.palladium.power.SuperpowerUtil;

public class HumanModel<T extends HumanEntity> extends PlayerModel<T> {
    private boolean isBruiser;
    private float partialTick;
    public HumanModel(ModelPart root, boolean slim) {
        super(root, slim);

    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount,
                ageInTicks, netHeadYaw, headPitch);

        isBruiser = entity instanceof BruiserCriminalEntity;

        if (SuperpowerUtil.hasSuperpower(entity, new ResourceLocation("ah", "luck"))) {
            this.head.yScale = 1.4F;
            this.hat.yScale = 1.4F;
            this.rightArm.xScale = 1.5F;
            this.rightArm.yScale = 1.5F;
            this.rightArm.zScale = 1.5F;
        }

        if (SuperpowerUtil.hasSuperpower(entity, new ResourceLocation("ah", "mob/big_head"))) {
            this.head.xScale = 1.1F;
            this.head.yScale = 1.8F;
            this.head.zScale = 1.1F;

            this.hat.xScale = 1.1F;
            this.hat.yScale = 1.8F;
            this.hat.zScale = 1.1F;
        }

        if (SuperpowerUtil.hasSuperpower(entity, new ResourceLocation("ah", "mob/2x_strength"))) {
            this.rightArm.xScale = 1.2F;
            this.rightArm.yScale = 1.2F;
            this.rightArm.zScale = 1.2F;

            this.leftArm.xScale = 1.2F;
            this.leftArm.yScale = 1.2F;
            this.leftArm.zScale = 1.2F;

        }
        if (entity instanceof ManiacCriminalEntity maniac) {

            if (maniac.isSpinning()) {
                this.rightArm.xRot = 0.0F;
                this.leftArm.xRot = 0.0F;

                this.rightArm.zRot = 1.5708F;
                this.leftArm.zRot = -1.5708F;
            }
    }

        if (!(entity instanceof BruiserCriminalEntity bruiser)) {
            return;
        }
        int startTick = bruiser.getSmashStartTick();

        if (startTick < 0) {
            return;
        }

        float elapsed = (float) (entity.level().getGameTime() - startTick) + partialTick;

        if (elapsed < 0 || elapsed > 22) {
            return;
        }

        float armRotation;

        if (elapsed < 10) {
            // Windup
            float progress = elapsed / 10.0F;
            armRotation = Mth.lerp(progress, 0.0F, -3.0F);

        } else if (elapsed < 14) {
            // Slam
            float progress = (elapsed - 10) / 4.0F;
            armRotation = Mth.lerp(progress, -3.0F, 1.2F);

        } else {
            // Recovery
            float progress = (elapsed - 14) / 8.0F;
            armRotation = Mth.lerp(progress, 1.2F, 0.0F);
        }

        this.rightArm.xRot = armRotation;
        this.leftArm.xRot = armRotation;

    }
    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer,
                               int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {

        //head/hat rendering
        poseStack.pushPose();
        if (isBruiser) {
            poseStack.scale(0.8F, 0.8F, 0.8F);
        }
        this.head.render(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);
        this.hat.render(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);

        poseStack.popPose();


        //body rendering
        poseStack.pushPose();
        if (isBruiser) {
            poseStack.scale(1.4F, 1.0F, 1.4F);
        }
        this.body.render(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);
        poseStack.popPose();

        //arms rendering
        poseStack.pushPose();

        if (isBruiser) {
            poseStack.translate(0.03F, 0.0F, 0.0F);
            poseStack.scale(1.5F, 1.5F, 1.5F);
        }

        this.rightArm.render(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);

        poseStack.popPose();

        poseStack.pushPose();

        if (isBruiser) {
            poseStack.translate(-0.03F, 0.0F, 0.0F);
            poseStack.scale(1.5F, 1.5F, 1.5F);
        }
        this.leftArm.render(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);
        poseStack.popPose();


        //legs
        this.rightLeg.render(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);
        this.leftLeg.render(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha);
    }




    @Override
    public void prepareMobModel(T entity, float limbSwing,
                                float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        this.partialTick = partialTick;
    }


}