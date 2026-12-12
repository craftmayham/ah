package com.craftmayham.ah.entity;


import com.craftmayham.ah.entity.goals.RangedGunAttack;
import lykrast.gunswithoutroses.GunsWithoutRoses;
import lykrast.gunswithoutroses.item.GunItem;
import lykrast.gunswithoutroses.item.IBullet;
import lykrast.gunswithoutroses.registry.GWRItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public class SharpShooterCriminalEntity extends HumanEntity implements RangedAttackMob {
    public SharpShooterCriminalEntity(EntityType<? extends HumanEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void tick() {
        super.tick();
        //add mob to villain team
        if (this.getServer() == null) return;
        Scoreboard scoreboard = this.getServer().getScoreboard();

        PlayerTeam team = scoreboard.getPlayerTeam("Villain");
        if (team != null) {
            scoreboard.addPlayerToTeam(
                    this.getScoreboardName(),
                    team
            );
        }

    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1,
                new RangedGunAttack<>(this, 1.0D, 20, 15.0F));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ARMOR, 0.1f)
                .add(Attributes.ATTACK_KNOCKBACK, 0f)
                .add(Attributes.ATTACK_DAMAGE, 2f);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float velocity) {
        ItemStack gunStack = this.getMainHandItem();

        // Make sure the mob is holding a Guns Without Roses gun.
        if (!(gunStack.getItem() instanceof GunItem gun)) {
            return;
        }

        // Use the bullet type you want the mob to fire.
        ItemStack ammo = new ItemStack(GWRItems.ironBullet.get());

        if (!(ammo.getItem() instanceof IBullet bullet)) {
            return;
        }
        if (gunStack.getItem() instanceof GunItem gunItem) {
            this.level().playSound((Player) null, this.getX(), this.getY(), this.getZ(), gunItem.getFireSound(), SoundSource.HOSTILE, 1.0F, target.level().getRandom().nextFloat() * 0.4F + 0.8F);
        }
        // Fire using Guns Without Roses' own projectile system.
        gun.shootAt(
                this,
                target,
                gunStack,
                ammo,
                bullet,
                1.0D,
                true
        );
    }

}

