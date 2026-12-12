package com.craftmayham.ah.client;


import com.craftmayham.ah.AhMod;
import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.threetag.palladium.power.SuperpowerUtil;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.resources.ResourceLocation;

@Mod.EventBusSubscriber(
        modid = "ah",
        value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public class DarknessVisionRenderer {

    private static final int RADIUS = 36;
    private static final int SCAN_INTERVAL = 5;

    private static final float INSET = 0.0F;
    private static final double HEIGHT_OFFSET = 0.015D;

    private static final List<Surface> SURFACES = new ArrayList<>();

    private static long lastScan = -1;
    private static BlockPos lastCenter = null;
    private static Level lastLevel = null;

    private static final RenderType DARKNESS_VISION = RenderType.create(
            "darkness_vision",
            DefaultVertexFormat.POSITION,
            com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS,
            1536,
            false,
            false,
            RenderType.CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(
                            () -> AhClientShaders.DARKNESS_VISION
                    ))
                    .setTextureState(new RenderStateShard.EmptyTextureStateShard(
                            () -> {},
                            () -> {}
                    ))
                    .createCompositeState(false)
    );


    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;

        if (player == null || level == null || !SuperpowerUtil.hasSuperpower(player,new ResourceLocation("ah","shadow_step")) || !player.isCrouching()) {
            return;
        }

        BlockPos center;

        if (ShadowSelfController.isEnabled() && ShadowSelfController.getFreeCamera() != null) {
            center = ShadowSelfController.getFreeCamera().blockPosition();
        } else {
            center = player.blockPosition();
        }
        long gameTime = level.getGameTime();

        if (lastLevel != level
                || lastCenter == null
                || !lastCenter.equals(center)
                || gameTime - lastScan >= SCAN_INTERVAL) {

            scan(level, center);
            lastCenter = center.immutable();
            lastLevel = level;
            lastScan = gameTime;
        }

        if (SURFACES.isEmpty()) {
            return;
        }

        render(event);
    }

    private static void scan(Level level, BlockPos center) {
        SURFACES.clear();

        int minY = Math.max(level.getMinBuildHeight(), center.getY() - 8);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + 2);

        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {

                if (x * x + z * z > RADIUS * RADIUS) continue;

                int worldX = center.getX() + x;
                int worldZ = center.getZ() + z;

                for (int y = maxY; y >= minY; y--) {
                    BlockPos pos = new BlockPos(worldX, y, worldZ);
                    BlockState state = level.getBlockState(pos);

                    if (state.isAir()) continue;

                    if (!state.isFaceSturdy(level, pos, Direction.UP)) continue;

                    BlockPos above = pos.above();

                    if (!level.getBlockState(above)
                            .getCollisionShape(level, above).isEmpty()) {
                        continue;
                    }

                    if (!AhMod.isDarkEnoughToSpawn(level, above)) {
                        continue;
                    }

                    VoxelShape shape = state.getShape(level, pos);

                    if (!shape.isEmpty()) {
                        SURFACES.add(new Surface(
                                worldX,
                                worldZ,
                                y + shape.max(Direction.Axis.Y)
                        ));
                    }

                    break;
                }
            }
        }


    }

    private static void render(RenderLevelStageEvent event) {
        Minecraft mc = Minecraft.getInstance();

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();

        var camera = event.getCamera().getPosition();
        poseStack.translate(-camera.x, -camera.y, -camera.z);

        Matrix4f matrix = poseStack.last().pose();

        MultiBufferSource.BufferSource buffers =
                mc.renderBuffers().bufferSource();

        RenderType renderType = DARKNESS_VISION;
        VertexConsumer consumer = buffers.getBuffer(renderType);

        for (Surface surface : SURFACES) {
            float x = surface.x;
            float z = surface.z;
            float y = (float) (surface.y + HEIGHT_OFFSET);

            float x1 = x + INSET;
            float x2 = x + 1.0F - INSET;
            float z1 = z + INSET;
            float z2 = z + 1.0F - INSET;

            vertex(consumer, matrix, x1, y, z1);
            vertex(consumer, matrix, x1, y, z2);
            vertex(consumer, matrix, x2, y, z2);
            vertex(consumer, matrix, x2, y, z1);
        }

// Textures for custom end portal renderer
        RenderSystem.setShaderTexture(
                0,
                new ResourceLocation("ah", "textures/environment/shadow_background.png")
        );

        RenderSystem.setShaderTexture(
                1,
                new ResourceLocation("ah", "textures/environment/shadow_foreground.png")
        );
        buffers.endBatch(renderType);
        poseStack.popPose();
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

    private record Surface(int x, int z, double y) {
    }


}

