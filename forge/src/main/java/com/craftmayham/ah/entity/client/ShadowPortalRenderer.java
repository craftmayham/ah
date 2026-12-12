package com.craftmayham.ah.entity.client;

import com.craftmayham.ah.client.AhClientShaders;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;

public class ShadowPortalRenderer<T extends Entity> extends EntityRenderer<T> {

    private static final ResourceLocation BACKGROUND =
            new ResourceLocation("ah", "textures/environment/shadow_background.png");

    private static final ResourceLocation FOREGROUND =
            new ResourceLocation("ah", "textures/environment/shadow_foreground.png");

    private static final RenderType DARKNESS_VISION = RenderType.create(
            "darkness_vision",
            DefaultVertexFormat.POSITION,
            VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(
                            () -> AhClientShaders.SHADOWPORTAL
                    ))
                    .setTextureState(new RenderStateShard.EmptyTextureStateShard(
                            () -> {},
                            () -> {}
                    ))
                    .createCompositeState(false)
    );

    public ShadowPortalRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(
            T entity,
            float entityYaw,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        poseStack.pushPose();

        float rotation = (entity.tickCount + partialTicks) * 2.0F;
        float time = entity.tickCount + partialTicks;

// Oscillates between 0 and 1
        float stretch = (float) Math.sin(time * 0.08F);

// Scale between 0.5 and 2.0
        float scale = 1.125F + stretch * 0.125F;


        VertexConsumer consumer = buffer.getBuffer(DARKNESS_VISION);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        poseStack.scale(scale, 1.0F, scale);
        renderPlane(consumer, poseStack,0.2F);
        poseStack.popPose();

        /*
        poseStack.pushPose();

        poseStack.mulPose(Axis.YP.rotationDegrees(-rotation + 45.0F));
        poseStack.scale(scale, 1.0F, 1.0F);
        renderPlane(consumer, poseStack,0.1F);
        poseStack.popPose();


         */
        poseStack.popPose();

        if (buffer instanceof MultiBufferSource.BufferSource source) {
            // Bind textures immediately before drawing
            RenderSystem.setShaderTexture(0, BACKGROUND);
            RenderSystem.setShaderTexture(1, FOREGROUND);

            source.endBatch(DARKNESS_VISION);
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private static void renderPlane(VertexConsumer consumer, PoseStack poseStack, Float yOffset) {
        Matrix4f matrix = poseStack.last().pose();

        vertex(consumer, matrix, -1.5F, yOffset, -1.5F);
        vertex(consumer, matrix, -0.5F, yOffset,  1.5F);
        vertex(consumer, matrix,  1.5F, yOffset,  1.5F);
        vertex(consumer, matrix,  0.5F, yOffset, -1.5F);
    }

    private static void vertex(
            VertexConsumer consumer,
            Matrix4f matrix,
            float x,
            float y,
            float z
    ) {
        consumer.vertex(matrix, x, y, z)
                .color(0, 0, 0, 255)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return BACKGROUND;
    }
}