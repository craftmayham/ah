package com.craftmayham.ah.entity;

import com.craftmayham.ah.util.HeroVillainNames;
import com.craftmayham.ah.util.NameManager;
import com.craftmayham.ah.util.ProfileUpdater;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.threetag.palladium.power.SuperpowerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HumanEntity extends Monster {
    public HumanEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        normalTargetGoal = new NearestAttackableTargetGoal<>(
                this, Player.class, true
        );

        throughWallsTargetGoal = new NearestAttackableTargetGoal<>(
                this, Player.class, false
        );

        this.targetSelector.addGoal(2, normalTargetGoal);
    }
    @Nullable
    private GameProfile profile;
    @Nullable
    private ResourceLocation skin;

    private boolean skinAvailable;

    private static final EntityDataAccessor<String> NAME = SynchedEntityData.defineId(HumanEntity.class, EntityDataSerializers.STRING);

    private NearestAttackableTargetGoal<Player> normalTargetGoal;
    private NearestAttackableTargetGoal<Player> throughWallsTargetGoal;
    private boolean wasSeeingThroughBlocks = false;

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
        boolean canSeeThroughBlocks = SuperpowerUtil.hasSuperpower(
                this,
                new ResourceLocation("ah", "see_through_blocks")
        );

        if (canSeeThroughBlocks != wasSeeingThroughBlocks) {
            this.targetSelector.removeGoal(normalTargetGoal);
            this.targetSelector.removeGoal(throughWallsTargetGoal);

            this.targetSelector.addGoal(
                    2,
                    canSeeThroughBlocks ? throughWallsTargetGoal : normalTargetGoal
            );

            wasSeeingThroughBlocks = canSeeThroughBlocks;
        }

    }
    @SuppressWarnings({"DataFlowIssue", "deprecation"})
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor pLevel, @NotNull DifficultyInstance pDifficulty, @NotNull MobSpawnType pReason, @Nullable SpawnGroupData pSpawnData, @Nullable CompoundTag spawnTag) {
        pSpawnData = super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData, spawnTag);
        RandomSource randomSource = pLevel.getRandom();

        if (!hasUsername())
            setUsername(NameManager.INSTANCE.getRandomName());


        if (this instanceof CriminalEntity || this instanceof BruiserCriminalEntity || this instanceof SharpShooterCriminalEntity || this instanceof ManiacCriminalEntity) {
            if (this instanceof CriminalEntity || this instanceof SharpShooterCriminalEntity || this instanceof ManiacCriminalEntity) {
                this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(getItem(new ResourceLocation("ah", "prisoner_jacket"))));
            }

            if (this instanceof SharpShooterCriminalEntity) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(getItem(new ResourceLocation("gunswithoutroses", "iron_gun"))));
            }

            if (this instanceof ManiacCriminalEntity) {
                this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_SWORD));
            }

            this.setItemSlot(EquipmentSlot.LEGS, new ItemStack(getItem(new ResourceLocation("ah", "prisoner_pants"))));
            this.setItemSlot(EquipmentSlot.FEET, new ItemStack(getItem(new ResourceLocation("ah", "prisoner_shoes"))));
        }
        ResourceLocation randomPower = RANDOM_POWERS[
                this.random.nextInt(RANDOM_POWERS.length)
                ];
        if (this.random.nextFloat() < 0.5F) {
            SuperpowerUtil.addSuperpower(this, randomPower);
        }

        this.setCustomName(Component.literal(
                HeroVillainNames.getRandomName(this.getRandom())
        ));
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            this.setDropChance(slot, 0.0F);
        }
        this.setCustomNameVisible(true);

        return pSpawnData;
    }

    public Item getItem(ResourceLocation resourceLocation) {
        Item item = BuiltInRegistries.ITEM.get(resourceLocation);
        return item;
    }

    @Override
    public float getPathfindingMalus(BlockPathTypes type) {
        if (SuperpowerUtil.hasSuperpower(this,new ResourceLocation("ah", "mob/intangibility"))) {
            return 0.0F;
        }
        return type.getMalus();
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1,new MeleeAttackGoal(this, 1.0D, false));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal(this, AbstractVillager.class, true));    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ARMOR, 0.1f)
                .add(Attributes.ATTACK_KNOCKBACK, 0f)
                .add(Attributes.ATTACK_DAMAGE, 2f);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        getEntityData().define(NAME, "");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (getCustomName() != null && getCustomName().getString().isEmpty())
            compound.remove("CustomName");

        String username = getUsername();
        if (!StringUtil.isNullOrEmpty(username))
            compound.putString("Username", username);

        if (profile != null && profile.isComplete())
            compound.put("Profile", NbtUtils.writeGameProfile(new CompoundTag(), profile));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        String username = compound.getString("Username");
        if (!StringUtil.isNullOrEmpty(username)) {
            setUsername(username);
        } else {
            setUsername(NameManager.INSTANCE.getRandomName());
        }

        if (compound.contains("Profile", Tag.TAG_COMPOUND)) {
            profile = NbtUtils.readGameProfile(compound.getCompound("Profile"));
        }

    }

    @Nullable
    public GameProfile getProfile() {
        if (profile == null && hasUsername()) {
            profile = new GameProfile(null, getUsername());
            ProfileUpdater.updateProfile(this);
        }

        return profile;
    }

    public void setProfile(@Nullable GameProfile profile) {
        this.profile = profile;
    }

    public boolean hasUsername() {
        return !StringUtil.isNullOrEmpty(getEntityData().get(NAME));
    }

    public String getUsername() {
        if (!hasUsername() && !level().isClientSide()) {
            setUsername(NameManager.INSTANCE.getRandomName());
        }

        return getEntityData().get(NAME);
    }

    public void setUsername(String username) {
        getEntityData().set(NAME, username);

        setProfile(null);

        if (!level().isClientSide()) {
            getProfile();
        }
    }

    @OnlyIn(Dist.CLIENT)
    public SkinManager.SkinTextureCallback getSkinCallback() {
        return (type, location, profileTexture) -> {
            if (type == MinecraftProfileTexture.Type.SKIN) {
                skin = location;
                skinAvailable = true;
            }
        };
    }

    @OnlyIn(Dist.CLIENT)
    public boolean isTextureAvailable() {
        return skinAvailable;
    }

    @SuppressWarnings("ConstantConditions")
    @OnlyIn(Dist.CLIENT)
    @Nullable
    public ResourceLocation getTexture() {
        return skin;
    }

    private static final ResourceLocation[] RANDOM_POWERS = {
            new ResourceLocation("ah", "mob/2x_strength"),
            new ResourceLocation("ah", "mob/big_head"),
            new ResourceLocation("ah", "mob/intangibility"),
            new ResourceLocation("ah", "mob/shadow_fade"),
            new ResourceLocation("ah", "mob/speedster"),
            new ResourceLocation("ah", "mob/tactile_pyrokinesis"),
            new ResourceLocation("ah", "mob/goliath"),
            new ResourceLocation("ah", "mob/electrified"),
            new ResourceLocation("ah", "mob/vibration"),
            new ResourceLocation("ah", "mob/living_water"),
            new ResourceLocation("ah", "mob/immortality"),
            new ResourceLocation("ah", "mob/copper")
    };
}


