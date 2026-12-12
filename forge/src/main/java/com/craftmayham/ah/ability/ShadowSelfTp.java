package com.craftmayham.ah.ability;

import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;

public class ShadowSelfTp extends Ability {
    @Override
    public void tick(LivingEntity entity, AbilityInstance entry,
                     IPowerHolder holder, boolean enabled) {

        if (entity.level().isClientSide()) return;
        if (enabled) {


            BlockPos shadowPos = BlockPos.of(AhModProperties.SHADOWSELF.get(entity));

            entity.teleportTo(shadowPos.getX(), shadowPos.getY(), shadowPos.getZ());

            entity.setPortalCooldown(10);
        }

    }

}