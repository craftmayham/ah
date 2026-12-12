package com.craftmayham.ah.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

public class MoonExplosion {
    private static final int FRAME_COUNT = 15;

    private static final ResourceLocation[] FRAMES = new ResourceLocation[FRAME_COUNT];

    static {
        for (int i = 0; i < FRAME_COUNT; i++) {
            FRAMES[i] = new ResourceLocation(
                    "minecraft",
                    "textures/particle/explosion_" + i + ".png"
            );
        }
    }
    private static int frame = 0;
    private static int tick = 0;
    private static int finalExplode = 0;
    private static float random = 0F;

    private static final int FRAME_DURATION = 1;
    private static int completedLoops = 0;
    private static final int MAX_LOOPS = 25;

    public static boolean hasExploded = false;

    private static float shakeX = 0F;
    private static float shakeY = 0F;

    private static final float SHAKE_INTENSITY = 0.5F;

    public static boolean isFinished() {
        return completedLoops >= MAX_LOOPS;
    }

    public static void tick() {
        if (completedLoops >= MAX_LOOPS) return;

        tick++;

        if (tick >= FRAME_DURATION) {
            tick = 0;
            frame++;

            if (frame >= FRAME_COUNT) {
                frame = 0;
                completedLoops++;
            }
        }
        if (isFinished()) {
            Minecraft.getInstance().gameRenderer.shutdownEffect();
        }
    }
    public static void render(PoseStack poseStack) {
            poseStack.pushPose();
        if (completedLoops >= MAX_LOOPS) {
            poseStack.popPose();
            return;
        }
        ResourceLocation artShader = new ResourceLocation("minecraft", "shaders/post/deconverge.json");

        if (Minecraft.getInstance().level.random.nextFloat() < 0.05F) {
            Minecraft.getInstance().player.playNotifySound(SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.4F);
            if (Minecraft.getInstance().gameRenderer.currentEffect() == null) {
                Minecraft.getInstance().gameRenderer.loadEffect(artShader);
            }

        } else if (Minecraft.getInstance().level.random.nextFloat() < 0.07F) {
            Minecraft.getInstance().player.playNotifySound(SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 3F, 0.7F);
        }
        shakeX = (Minecraft.getInstance().level.random.nextFloat() * 2F - 1F) * SHAKE_INTENSITY;
        shakeY = (Minecraft.getInstance().level.random.nextFloat() * 2F - 1F) * SHAKE_INTENSITY;
        Minecraft.getInstance().player.turn(shakeX, shakeY);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();

            // Draw over existing sky geometry.
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);

            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderTexture(0, FRAMES[frame]);
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();

        Matrix4f matrix = poseStack.last().pose();

        float size = 8.0F;

        buffer.begin(
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX
        );
        Level level = Minecraft.getInstance().player.level();

        if (frame == 0) {
            random = level.getRandom().nextFloat();
        }
        drawQuad(buffer, matrix, size * random, 0.2F * random - 3, -99.9F, 0.2F * random + 4,0F,0F);
        drawQuad(buffer, matrix, size-4F * random, 5F + 0.4F * random + 2.0F, -99.9F, 0.5F * random + 2F,0F,0F);
        drawQuad(buffer, matrix, size-2F * random, 0.2F * random - 0.7F - 4.0F, -99.9F, -8F * 0.2F * random - 3,0F,0F);

        BufferUploader.drawWithShader(buffer.end());

        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();

        poseStack.popPose();
    }
    private static void drawQuad(
            BufferBuilder buffer,
            Matrix4f matrix,
            float size,
            float x,
            float y,
            float z,
            float u,
            float v
    ) {
        buffer.vertex(matrix, x - size, y, z + size)
                .uv(0, 1).endVertex();

        buffer.vertex(matrix, x + size, y, z + size)
                .uv(1, 1).endVertex();

        buffer.vertex(matrix, x + size, y, z - size)
                .uv(1, 0).endVertex();

        buffer.vertex(matrix, x - size, y, z - size)
                .uv(0, 0).endVertex();
    }
}

