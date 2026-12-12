package com.craftmayham.ah.entity.shadowself;


import net.minecraft.util.Mth;
import net.minecraft.client.player.LocalPlayer;

public class ShadowSelfSmokeHandler {

    private static float intensity;

    public static void tick(LocalPlayer player) {
        if (player == null) {
            intensity = 0.0F;
            return;
        }

        float healthPercent =
                player.getHealth() / player.getMaxHealth();

        float target = 1.0F - Mth.clamp(
                healthPercent / 0.5F,
                0.0F,
                1.0F
        );

        intensity = Mth.lerp(
                0.12F,
                intensity,
                target
        );
    }

    public static float getIntensity() {
        return intensity;
    }
}