package com.craftmayham.ah.entity;


import com.craftmayham.ah.entity.goals.GroundSmashAttack;
import com.craftmayham.ah.entity.goals.SpinAttack;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

public class ManiacCriminalEntity extends HumanEntity {

    private static final EntityDataAccessor<Integer> SPIN_START =
            SynchedEntityData.defineId(
                    ManiacCriminalEntity.class,
                    EntityDataSerializers.INT
            );

    private static final EntityDataAccessor<Boolean> SPINNING =
            SynchedEntityData.defineId(
                    ManiacCriminalEntity.class,
                    EntityDataSerializers.BOOLEAN
            );

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SPIN_START, -1);

        this.entityData.define(SPINNING, false);
    }

    public void startSpinAnimation() {
        if (!level().isClientSide) {
            this.entityData.set(SPIN_START, (int) level().getGameTime());
        }
    }

    public int getSpinStartTick() {
        return this.entityData.get(SPIN_START);
    }
    public ManiacCriminalEntity(EntityType<? extends HumanEntity> entityType, Level level) {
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
                new SpinAttack(this, 20.0, 8.0, 1.5, 100, 50));
        this.goalSelector.addGoal(2,new MeleeAttackGoal(this, 1.0D, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, Player.class, true));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal(this, AbstractVillager.class, false));    }



    public void setSpinning(boolean spinning) {
        this.entityData.set(SPINNING, spinning);
    }

    public boolean isSpinning() {
        return this.entityData.get(SPINNING);
    }
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ARMOR, 0.1f)
                .add(Attributes.ATTACK_KNOCKBACK, 0f)
                .add(Attributes.ATTACK_DAMAGE, 2f);
    }


}

