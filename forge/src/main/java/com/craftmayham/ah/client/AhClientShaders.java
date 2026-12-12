
package com.craftmayham.ah.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;

@Mod.EventBusSubscriber(
        modid = "ah",
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class AhClientShaders {

    public static ShaderInstance DARKNESS_VISION;
    public static ShaderInstance SHADOWPORTAL;



    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {

        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        new ResourceLocation("ah", "rendertype_shadow"),
                        DefaultVertexFormat.POSITION
                ),
                shader -> DARKNESS_VISION = shader
        );

        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        new ResourceLocation("ah", "rendertype_shadow_portal"),
                        DefaultVertexFormat.POSITION
                ),
                shader -> SHADOWPORTAL = shader
        );
    }
}
