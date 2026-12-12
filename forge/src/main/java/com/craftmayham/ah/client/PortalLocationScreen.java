package com.craftmayham.ah.client;

import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladiumcore.event.ClientTickEvents;
import net.threetag.palladiumcore.registry.client.OverlayRegistry;

public class PortalLocationScreen implements OverlayRegistry.IngameOverlay, ClientTickEvents.ClientTick {

    public PortalLocationScreen() {
        ClientTickEvents.CLIENT_PRE.register(this);
    }



    @Override
    public void render(Minecraft minecraft, Gui gui, GuiGraphics guiGraphics, float partialTicks, int width, int height) {
        var player = minecraft.player;
        if (player == null) return;
        if (!SuperpowerUtil.hasSuperpower(player,new ResourceLocation("ah","shadow_step"))) return;

        guiGraphics.drawString(minecraft.font,"Portal Positions:",10,2,1836088);

        guiGraphics.drawString(minecraft.font,"1: " + BlockPos.of(AhModProperties.PORTALPOS1.get(player)),10,15,1836088);
        guiGraphics.drawString(minecraft.font,"2: " + BlockPos.of(AhModProperties.PORTALPOS2.get(player)),10,30,1836088);

    }

    @Override
    public void clientTick(Minecraft minecraft) {

    }
}
