package com.craftmayham.ah.entity;

import com.craftmayham.ah.AhMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

public class ShadowPortalEntity extends Entity {
    private long destination;
    private UUID otherEnd;



    public ShadowPortalEntity(EntityType<? extends Entity> entityType, Level level) {

        super(entityType, level);
        this.destination = 0L;
        this.otherEnd = this.uuid;
    }

    @Override
    protected void defineSynchedData() {

    }

    @Override
    public void tick() {
        super.tick();

        double radius = 1.0;
        AABB box = this.getBoundingBox().inflate(radius);

        for (Entity entity : this.level().getEntitiesOfClass(
                Entity.class, box, e->!e.isOnPortalCooldown())) {
            if (entity != this) {
                BlockPos blockPos = BlockPos.of(destination);
                entity.teleportTo(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                this.level().playSound(
                        null,
                        entity.getX(),
                        entity.getY(),
                        entity.getZ(),
                        SoundEvents.ENDERMAN_TELEPORT,
                        SoundSource.PLAYERS,
                        0.5F,
                        0.8F
                );
                entity.setPortalCooldown(100);
            }
            }

        // If area is too bright
        if (!AhMod.isDarkEnoughToSpawn(this.level(), this.blockPosition())) {
            this.discard();
        }


        // If other portal is destroyed
        if (this.level() instanceof ServerLevel serverLevel) {
            Entity entity = serverLevel.getEntity(this.otherEnd);
            if (entity == null) {
                this.discard();
            }
        }


    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        this.destination = compound.getLong("destination");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.putLong("destination", this.destination);
    }

    public void setDestination(long destination,UUID otherEnd) {
        this.destination = destination;
        this.otherEnd = otherEnd;
    }


    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ARMOR, 0.1f)
                .add(Attributes.ATTACK_KNOCKBACK, 0f)
                .add(Attributes.ATTACK_DAMAGE, 2f);
    }
}
