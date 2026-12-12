package com.craftmayham.ah.entity.goals;

import lykrast.gunswithoutroses.item.GunItem;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;


import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;

public class RangedGunAttack<T extends Mob & RangedAttackMob> extends Goal {

    private final T mob;
    private final double speedModifier;
    private final int attackInterval;
    private final float attackRadiusSqr;

    private int attackTime = -1;
    private int seeTime;

    public RangedGunAttack(T mob, double speedModifier, int attackInterval, float attackRadius) {
        this.mob = mob;
        this.speedModifier = speedModifier;
        this.attackInterval = attackInterval;
        this.attackRadiusSqr = attackRadius * attackRadius;

        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private boolean isHoldingGun() {
        return this.mob.isHolding(stack -> stack.getItem() instanceof GunItem);
    }

    @Override
    public boolean canUse() {
        return this.mob.getTarget() != null && this.isHoldingGun();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse() && !this.mob.getNavigation().isDone()
                || this.mob.getTarget() != null && this.isHoldingGun();
    }

    @Override
    public void start() {
        this.attackTime = -1;
        this.seeTime = 0;
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.seeTime = 0;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();

        if (target == null) {
            return;
        }

        double distance = this.mob.distanceToSqr(target);
        boolean hasLineOfSight = this.mob.getSensing().hasLineOfSight(target);

        if (hasLineOfSight != (this.seeTime > 0)) {
            this.seeTime = 0;
        }

        this.seeTime += hasLineOfSight ? 1 : -1;

        if (distance > this.attackRadiusSqr || this.seeTime < 20) {
            this.mob.getNavigation().moveTo(target, this.speedModifier);
        } else {
            this.mob.getNavigation().stop();
        }

        this.mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.attackTime > 0) {
            --this.attackTime;
        }

        if (this.attackTime <= 0 && hasLineOfSight && distance <= this.attackRadiusSqr) {
            this.mob.performRangedAttack(target, 1.0F);
            this.attackTime = this.attackInterval;
        }
    }
}

