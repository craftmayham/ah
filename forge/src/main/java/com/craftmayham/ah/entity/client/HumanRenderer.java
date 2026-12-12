package com.craftmayham.ah.entity.client;

import com.craftmayham.ah.entity.BruiserCriminalEntity;
import com.craftmayham.ah.entity.CriminalEntity;
import com.craftmayham.ah.entity.HumanEntity;
import com.craftmayham.ah.entity.ManiacCriminalEntity;
import com.mojang.authlib.minecraft.client.MinecraftClient;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import lykrast.gunswithoutroses.item.GunItem;
import net.minecraft.client.model.HumanoidArmorModel;

import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ArrowLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class HumanRenderer extends MobRenderer<HumanEntity, HumanModel<HumanEntity>> {
    private static final ResourceLocation ZOMBIE_LOCATION = new ResourceLocation("hsmputil", "textures/entity/prisoner_steve.png");
    private MinecraftClient mcClient;


    private final HumanModel<HumanEntity> HumanModel;
    private final HumanModel<HumanEntity> slimModel;
    private final RenderLayer<HumanEntity, HumanModel<HumanEntity>> playerArmorModel;
    private final RenderLayer<HumanEntity, HumanModel<HumanEntity>> slimArmorModel;

    private final int armorLayerIndex;

    ModelPart head = model.head;


    public HumanRenderer(EntityRendererProvider.Context context) {
        super(
                context,
                new HumanModel<>(context.bakeLayer(ModelLayers.PLAYER), false),
                0.5f
        );

        HumanModel = this.model;

        slimModel = new HumanModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);

        playerArmorModel = new HumanoidArmorLayer<>(
                this,
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()
        );
        slimArmorModel = new HumanoidArmorLayer<>(
                this,
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM_OUTER_ARMOR)),
                context.getModelManager()
        );

        var arrowLayer = new ArrowLayer<>(context, this);
        this.addLayer(arrowLayer);
        armorLayerIndex = layers.indexOf(arrowLayer);


        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override
    public void render(@NotNull HumanEntity pEntity, float pEntityYaw, float pPartialTicks, @NotNull PoseStack pMatrixStack, @NotNull MultiBufferSource pBuffer, int pPackedLight) {
        boolean slim = FakePlayerSkin.getPlayerSkinType(pEntity.getProfile()) == FakePlayerSkin.SkinType.SLIM;

        model = slim ? slimModel : HumanModel;
        layers.remove(playerArmorModel);
        layers.remove(slimArmorModel);

        layers.add(armorLayerIndex, slim ? slimArmorModel : playerArmorModel);
        //item rendering
        ItemStack stack = pEntity.getMainHandItem();
        if (!stack.isEmpty()) {
            if (stack.getItem() instanceof GunItem) {
                setHandPose(pEntity, com.craftmayham.ah.entity.client.HumanModel.ArmPose.BOW_AND_ARROW);
            }

        }
        super.render(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight);

    }
    private void setHandPose(HumanEntity entity, HumanModel.ArmPose pose) {
        if (entity.getMainArm() == HumanoidArm.RIGHT) {
            model.rightArmPose = pose;
        } else {
            model.leftArmPose = pose;
        }
    }
    @Override
    protected void scale(HumanEntity entity, PoseStack poseStack, float partialTick) {
        if (entity instanceof BruiserCriminalEntity) {
            poseStack.scale(1.5F, 1.5F, 1.5F);
        }
        else {
            poseStack.scale(1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    protected void setupRotations(
            HumanEntity entity,
            PoseStack poseStack,
            float ageInTicks,
            float rotationYaw,
            float partialTicks
    ) {
        super.setupRotations(entity, poseStack, ageInTicks, rotationYaw, partialTicks);
        if (entity instanceof ManiacCriminalEntity maniac) {
            if (maniac.isSpinning()) {
                float spinSpeed = -45.0F;

                float spin = (maniac.tickCount + partialTicks) * spinSpeed;

                poseStack.mulPose(
                        Axis.YP.rotationDegrees(spin)
                );
            }
        }
    }

    @Override
    public ResourceLocation getTextureLocation(HumanEntity entity) {
        return FakePlayerSkin.getPlayerSkin(entity);
    }
}

