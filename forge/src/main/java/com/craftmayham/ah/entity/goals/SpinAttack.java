package com.craftmayham.ah.entity.goals;

import com.craftmayham.ah.entity.BruiserCriminalEntity;
import com.craftmayham.ah.entity.ManiacCriminalEntity;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.List;

public class SpinAttack extends Goal {
    private final ManiacCriminalEntity mob;

    private final double range;
    private final double damage;
    private final double knockback;

    private final int spinDuration;
    private final int cooldownDuration;
    private double angle;
    private boolean hasHit;

    private int attackTimer;
    private int cooldown;
    private static final double END_RADIUS = 0.65;
    private static final double ROTATION_SPEED = 0.22;



    public SpinAttack(
            ManiacCriminalEntity mob,
            double range,
            double damage,
            double knockback,
            int spinDuration,
            int cooldownDuration
    ) {
        this.mob = mob;
        this.range = range;
        this.damage = damage;
        this.knockback = knockback;
        this.spinDuration = spinDuration;
        this.cooldownDuration = cooldownDuration;

        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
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
        mob.setSpinning(true);
        attackTimer = spinDuration;
        hasHit = false;

        LivingEntity target = mob.getTarget();

        if (target != null) {
            angle = Math.atan2(
                    mob.getZ() - target.getZ(),
                    mob.getX() - target.getX()
            );
        }

        mob.getNavigation().stop();
        mob.startSpinAnimation();
        mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.IRON_SWORD));
    }

    @Override
    public void tick() {

        LivingEntity target = mob.getTarget();

        if (target == null) {
return;
        }
        attackTimer--;

        if (attackTimer > 0) {
            spin(target);
        } else {
            cooldown = cooldownDuration;
        }
    }

    private void spin(LivingEntity target) {

        //Progress through the attack (0 to 1)
        double progress = 1.0 -
                ((double) attackTimer / spinDuration);

        progress = Math.max(0.0, Math.min(1.0, progress));

        //Gradually reduce the orbit radius
        double radius = range
                + (END_RADIUS - range) * progress;

        // Rotate around the target
        angle += ROTATION_SPEED;

        // Calculate destination
        double x = target.getX()
                + Math.cos(angle) * radius;

        double z = target.getZ()
                + Math.sin(angle) * radius;

        double y = target.getY()
                + target.getBbHeight() * 0.5
                - mob.getBbHeight() * 0.5;

        if (mob.horizontalCollision && mob.onGround()) {
            mob.getJumpControl().jump();
        }

        double speed = 1.0 + progress;

        mob.getMoveControl().setWantedPosition(
                x,
                y,
                z,
                speed
        );


        //Attack
        if (!hasHit && mob.getBoundingBox()
                .inflate(0.15)
                .intersects(target.getBoundingBox())) {

            hasHit = true;

            target.hurt(
                    mob.damageSources().mobAttack(mob),
                    (float) damage
            );

            Vec3 direction = mob.position()
                    .subtract(target.position());

            direction = new Vec3(
                    direction.x,
                    0,
                    direction.z
            ).normalize();

            mob.setDeltaMovement(
                    direction.x * 1.2,
                    0.35,
                    direction.z * 1.2
            );

            mob.hasImpulse = true;

            attackTimer = 0;
            cooldown = cooldownDuration;
        }
    }


    @Override
    public void stop() {
        attackTimer = 0;
        mob.getNavigation().stop();
        mob.setSpinning(false);
        mob.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.AIR));
    }
}
