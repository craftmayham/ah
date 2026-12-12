package com.craftmayham.ah.ability;

import com.craftmayham.ah.entity.shadowself.ShadowSelf;

import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladiumcore.util.Platform;
import org.jetbrains.annotations.ApiStatus;


public class ShadowTravel extends Ability {
    @Override
    public void tick(LivingEntity entity, AbilityInstance entry,
                     IPowerHolder holder, boolean enabled) {

        if (!entity.level().isClientSide()) return;

        DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ShadowSelfController.tick(entity, enabled)
        );
    }

    @Override
    public void firstTick(LivingEntity entity, AbilityInstance entry,
                     IPowerHolder holder, boolean enabled) {
        if (!entity.level().isClientSide()) return;
        if (!enabled) return;
        entity.playSound(SoundEvents.GENERIC_SWIM, 0.5F, 0.1F);
    }

    @Override
    public void lastTick(LivingEntity entity, AbilityInstance entry,
                          IPowerHolder holder, boolean enabled) {
        if (!entity.level().isClientSide()) return;
        entity.playSound(SoundEvents.GENERIC_SWIM, 0.5F, 0.1F);
    }

}
