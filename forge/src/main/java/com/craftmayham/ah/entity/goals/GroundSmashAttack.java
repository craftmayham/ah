package com.craftmayham.ah.entity.goals;

import com.craftmayham.ah.entity.BruiserCriminalEntity;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.EnumSet;
import java.util.List;

public class GroundSmashAttack extends Goal {
    private final BruiserCriminalEntity mob;

    private final double range;
    private final double damage;
    private final double knockback;

    private final int windupDuration;
    private final int cooldownDuration;

    private int attackTimer;
    private int cooldown;

    public GroundSmashAttack(
            BruiserCriminalEntity mob,
            double range,
            double damage,
            double knockback,
            int windupDuration,
            int cooldownDuration
    ) {
        this.mob = mob;
        this.range = range;
        this.damage = damage;
        this.knockback = knockback;
        this.windupDuration = windupDuration;
        this.cooldownDuration = cooldownDuration;

        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }
    @Override
    public boolean canUse() {
        if (cooldown > 0) {
            cooldown--;
            return false;
        }

        LivingEntity target = mob.getTarget();

        return target != null
                && target.isAlive()
                && mob.distanceToSqr(target) <= range * range;
    }

    @Override
    public boolean canContinueToUse() {
        return attackTimer > 0;
    }

    @Override
    public void start() {
        attackTimer = windupDuration;
        mob.getNavigation().stop();
        mob.startSmashAnimation();
    }

    @Override
    public void tick() {
        mob.getNavigation().stop();

        LivingEntity target = mob.getTarget();

        if (target != null) {
            mob.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        attackTimer--;

        if (attackTimer == 0) {
            smash();
            cooldown = cooldownDuration;
        }
    }

    private void smash() {
        if (mob.level() instanceof ServerLevel serverLevel) {
            double radius = range;
            serverLevel.sendParticles(
                    ParticleTypes.EXPLOSION,
                    mob.getX(),
                    mob.getY()+0.3,
                    mob.getZ(),
                    3,
                    0.5,
                    0.5,
                    0.5,
                    0.2
            );
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), mob.getX(), mob.getY(), mob.getZ(),40,radius * 0.6, 0.2, radius * 0.6, 0.2);
        }
        mob.level().playSound(
                null,
                mob.getX(),
                mob.getY(),
                mob.getZ(),
                SoundEvents.STONE_BREAK,
                SoundSource.HOSTILE,
                1.2F,
                1.1F
        );
        mob.level().playSound(
                null,
                mob.getX(),
                mob.getY(),
                mob.getZ(),
                SoundEvents.GENERIC_EXPLODE,
                SoundSource.HOSTILE,
                1.2F,
                0.5F
        );
        AABB area = mob.getBoundingBox().inflate(range, 1.0, range);

        List<LivingEntity> entities = mob.level().getEntitiesOfClass(
                LivingEntity.class,
                area,
                entity -> entity != mob && entity.isAlive()
        );

        for (LivingEntity entity : entities) {
            entity.hurt(mob.damageSources().mobAttack(mob), (float) damage);

            double dx = entity.getX() - mob.getX();
            double dz = entity.getZ() - mob.getZ();

            double distance = Math.sqrt(dx * dx + dz * dz);

            if (distance > 0.0) {
                entity.knockback(
                        knockback,
                        -dx / distance,
                        -dz / distance
                );
            }
        }
    }

    @Override
    public void stop() {
        attackTimer = 0;
    }
}
