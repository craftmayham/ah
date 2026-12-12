package com.craftmayham.ah.client;

import com.craftmayham.ah.mixin.PostChainAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.threetag.palladium.power.ability.ShaderEffectAbility;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = "ah",
        value = Dist.CLIENT
)
public class ShadowSelfSmokeRenderer {

    private static final ResourceLocation SHADER =
            new ResourceLocation(
                    "ah",
                    "shaders/post/shadow_self_smoke.json"
            );

    private static final long START_TIME = System.nanoTime();

    private static float getShaderTime() {
        return (System.nanoTime() - START_TIME)
                / 1_000_000_000.0F;
    }

    @SubscribeEvent
    public static void onRenderTick(
            TickEvent.RenderTickEvent event
    ) {
        if (event.phase != TickEvent.RenderTickEvent.Phase.START)
            return;

        Minecraft mc = Minecraft.getInstance();

        if (mc.player == null || mc.level == null)
            return;

        //Check whether the Palladium shader ability is active
        ResourceLocation activeShader =
                ShaderEffectAbility.get(mc.player);

        if (!SHADER.equals(activeShader))
            return;

        PostChain chain = mc.gameRenderer.currentEffect();

        if (chain == null ||
                !chain.getName().equals(SHADER.toString()))
            return;

        float time = getShaderTime();

        //Shader is fully enabled while the ability is active
        float intensity = 1.0F;

        for (PostPass pass :
                ((PostChainAccessor) chain).ah$getPasses()) {

            var effect = pass.getEffect();

            var timeUniform = effect.getUniform("Time");
            var intensityUniform = effect.getUniform("Intensity");

            if (timeUniform != null)
                timeUniform.set(time);

            if (intensityUniform != null)
                intensityUniform.set(intensity);
        }
    }
}