package com.craftmayham.ah.client;

import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.threetag.palladium.client.screen.AbilityBarRenderer;
import net.threetag.palladium.power.PowerUtil;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladiumcore.event.ClientTickEvents;
import net.threetag.palladiumcore.registry.client.OverlayRegistry;

import java.util.Collection;

public class AllForOneScreen implements OverlayRegistry.IngameOverlay, ClientTickEvents.ClientTick {

    public AllForOneScreen() {
        ClientTickEvents.CLIENT_PRE.register(this);
    }



    @Override
    public void render(Minecraft minecraft, Gui gui, GuiGraphics guiGraphics, float partialTicks, int width, int height) {
        var player = minecraft.player;
        if (player == null) return;
        if (!SuperpowerUtil.hasSuperpower(player,new ResourceLocation("ah","all_for_one"))) return;
        System.out.println("AllForOneScreen render called");
        int y = 15;

        var powerIds = PowerUtil.getPowerIds(player);
        var iterator = powerIds.iterator();

        var selectedList = AbilityBarRenderer.getSelectedList();

        ResourceLocation selectedPowerId = selectedList != null
                ? selectedList.getPower().getId()
                : null;

        for (int i = 0; i < 8; i++) {
            String line;
            int color = ChatFormatting.RED.getColor();

            if (iterator.hasNext()) {
                ResourceLocation id = iterator.next();

                line = (i + 1) + ". " +
                        id.getPath()
                                .replace("mob/", "")
                                .replace("_", " ")
                                .toUpperCase();
                if (id.equals(selectedPowerId)) {
                    color = ChatFormatting.GREEN.getColor();
                }
            } else {
                line = (i + 1) + ". EMPTY";
            }

            guiGraphics.drawString(
                    minecraft.font,
                    line,
                    10,
                    y,
                    color
            );

            y += 12;
        }
    }

    @Override
    public void clientTick(Minecraft minecraft) {

    }
}
