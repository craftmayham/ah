package com.craftmayham.ah.client;

import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.Scoreboard;
import net.threetag.palladium.client.screen.power.PowersScreen;
import net.threetag.palladium.event.PalladiumClientEvents;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladium.util.property.PropertyManager;
import org.joml.Quaternionf;
public class SkillPointScreen {
    public SkillPointScreen() {
        PalladiumClientEvents.RENDER_POWER_SCREEN.register(this::SkillPointScreen);
    }



    private void SkillPointScreen(
            PowersScreen screen,
            GuiGraphics guiGraphics,
            int mouseX,
            int mouseY,
            float partialTick,
            ResourceLocation tab
    ) {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.player == null) return;

        if (tab == null || !tab.toString().contains("ah:")) return;

        var entity = minecraft.player;

        Scoreboard scoreboard = entity.getScoreboard();

        Objective objective = scoreboard.getObjective("ah.skill_points");

        int width = screen.width / 2;
        int height = screen.height / 2;

        int skillPoints = 0;
        if (objective != null) {
            Score score = scoreboard.getOrCreatePlayerScore(
                    entity.getScoreboardName(),
                    objective
            );

            if (score != null) {
                skillPoints = score.getScore();
            }
        }

        String path = tab.getPath().replace("_", " ");
        String superpower = path.substring(0, 1).toUpperCase() + path.substring(1);        String description = AhPowerDescriptions.getDescription(tab);

        int nameheight = 110;
        if (SuperpowerUtil.getSuperpowerIds(entity).size() > 1) {
            nameheight = 135;
        }

        guiGraphics.blit(
                ResourceLocation.fromNamespaceAndPath("ah", "textures/icons/license.png"),
                width - 254, height - 81,
                0, 0, 128, 64, 128, 64
        );

        guiGraphics.drawString(
                minecraft.font,
                Component.literal(String.valueOf(skillPoints)),
                width - 151, height - 46,
                0xE0E0E0
        );

        guiGraphics.drawString(
                minecraft.font,
                Component.literal(superpower),
                width - 125, height - nameheight,
                0xFFFFFF
        );

        guiGraphics.drawString(
                minecraft.font,
                Component.literal(description),
                width - 140, height + 100,
                0xFFFFFF
        );

        float yaw = -(entity.yBodyRot + entity.tickCount * 2 * (float) Math.PI / 180);

        InventoryScreen.renderEntityInInventory(
                guiGraphics,
                width - 216,
                height - 20,
                30,
                new Quaternionf(
                        (float) Math.cos(0.5 * yaw),
                        0,
                        (float) -Math.sin(0.5 * yaw),
                        0
                ),
                null,
                entity
        );
    }
}