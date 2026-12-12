package com.craftmayham.ah.ability;

import com.craftmayham.ah.client.DarknessVisionRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;

import net.threetag.palladium.util.property.BooleanProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.PropertyManager;
import net.threetag.palladium.util.property.SyncType;

public class DoubleJumpAbility extends Ability {
    public static final PalladiumProperty<Boolean> JUMPED = new BooleanProperty("jump").sync(SyncType.NONE);
    public static final PalladiumProperty<Boolean> DOUBLE_JUMPED = new BooleanProperty("double_jump").sync(SyncType.NONE);

    @Override
    public void registerUniqueProperties(PropertyManager manager) {
        manager.register(JUMPED,false);
        manager.register(DOUBLE_JUMPED,false);

    }
    @Override
    public void tick(LivingEntity entity, AbilityInstance instance, IPowerHolder holder, boolean enabled) {
        if (entity == null) return;
        boolean jumped = instance.getProperty(JUMPED);
        boolean doubleJumped = instance.getProperty(DOUBLE_JUMPED);
        Vec3 direction = entity.getLookAngle();

        if (entity.onGround()) {
            instance.setUniqueProperty(JUMPED,false);
            instance.setUniqueProperty(DOUBLE_JUMPED,false);
        }



        if (!entity.onGround()) {
        instance.setUniqueProperty(JUMPED,true);
        }

        if (jumped && !doubleJumped && enabled) {
            entity.playSound(SoundEvents.EXPERIENCE_BOTTLE_THROW,1.0F, 1.0F);
            entity.setDeltaMovement(direction.x * 1.2, 1.3, direction.z * 1.2);
            instance.setUniqueProperty(DOUBLE_JUMPED,true);
        }

    }
}
