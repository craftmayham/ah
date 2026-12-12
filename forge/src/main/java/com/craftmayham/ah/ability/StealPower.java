package com.craftmayham.ah.ability;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.PowerUtil;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.EntityUtil;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.PropertyManager;
import net.threetag.palladium.util.property.SyncType;
import net.threetag.palladium.util.property.Vec3Property;

public class StealPower extends Ability {
    public static final PalladiumProperty<Vec3> TARGET = new Vec3Property("distance").sync(SyncType.NONE);
    @Override
    public void registerUniqueProperties(PropertyManager manager) {
        manager.register(TARGET, Vec3.ZERO);
    }
    @Override
    public void tick(LivingEntity entity, AbilityInstance entry,
                     IPowerHolder holder, boolean enabled) {
        HitResult hit = null;
        if (enabled) {
            hit = updateTargetPos(entity, entry, 1F);
        } else {
            hit = null;
        }
        if (hit == null) return;
        boolean hasSixPowers = PowerUtil.getPowerIds(entity)
                .stream()
                .filter(id -> id.getNamespace().equals("ah")
                        && id.getPath().startsWith("mob/"))
                .count() > 6;
        if (hasSixPowers) {
            entity.sendSystemMessage(Component.literal("Your body cannot take any more powers"));

            return;
        }
        if (hit instanceof EntityHitResult entityHitResult) {
            if (!entity.level().isClientSide && entityHitResult.getEntity() instanceof LivingEntity livingEntity) {
                boolean hasMobPower = PowerUtil.getPowerIds(livingEntity)
                        .stream()
                        .anyMatch(id -> id.getNamespace().equals("ah")
                                && id.getPath().startsWith("mob/"));
                boolean hasOnePower = !SuperpowerUtil.getSuperpowerIds(livingEntity).isEmpty();
                if (hasMobPower && hasOnePower) {
                    ResourceLocation mobPower = PowerUtil.getPowerIds(livingEntity)
                            .stream()
                            .filter(id -> id.getNamespace().equals("ah")
                                    && id.getPath().startsWith("mob/"))
                            .findFirst()
                            .orElse(null);
                    SuperpowerUtil.removeSuperpower(livingEntity, mobPower);
                    SuperpowerUtil.addSuperpower(entity, mobPower);
                    entity.sendSystemMessage(Component.literal("Stole:" + mobPower));

                } else if (!hasMobPower && hasOnePower) {
                    entity.sendSystemMessage(Component.literal("The mob resists your pull..."));
                } else {
                    entity.sendSystemMessage(Component.literal("The mob has no power"));
                }
                }
        }
    }

    public static HitResult updateTargetPos(LivingEntity living, AbilityInstance entry, float partialTick) {
        try {
            var start = living.getEyePosition(partialTick);
            var end = start.add(EntityUtil.getLookVector(living, partialTick).scale(5));
            HitResult endHit = EntityUtil.rayTraceWithEntities(living, start, end, start.distanceTo(end), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, en -> true);
            entry.setUniqueProperty(TARGET, endHit.getLocation());
            return endHit;
        } catch (Exception e) {

            return null;
        }
    }
}
