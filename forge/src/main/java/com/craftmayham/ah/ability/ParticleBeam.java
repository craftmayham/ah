package com.craftmayham.ah.ability;

import com.craftmayham.ah.AhMod;
import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;
import net.threetag.palladium.util.EntityUtil;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.PropertyManager;
import net.threetag.palladium.util.property.SyncType;
import net.threetag.palladium.util.property.Vec3Property;
import org.joml.Vector3f;

import java.util.UUID;

public class ParticleBeam extends Ability {
    public static final PalladiumProperty<Vec3> TARGET = new Vec3Property("distance").sync(SyncType.NONE);


    @Override
    public void registerUniqueProperties(PropertyManager manager) {
        manager.register(TARGET, Vec3.ZERO);
    }
    @Override
    public void tick(LivingEntity entity, AbilityInstance entry,
                     IPowerHolder holder, boolean enabled) {


        HitResult hit = null;
        hit = updateTargetPos(entity, entry, 1F);
        if (enabled && !entity.level().isClientSide) {
            if (entity.level() instanceof ServerLevel serverLevel) {
                if (hit == null || hit.getType() == HitResult.Type.MISS) return;

                Vec3 start = entity.getEyePosition();
                Vec3 end = hit.getLocation();
                double distance = start.distanceTo(end);

                for (double i = 0; i < distance; i += 0.2) {
                    Vec3 pos = start.add(
                            end.subtract(start).normalize().scale(i)
                    );

                    serverLevel.sendParticles(
                            new DustParticleOptions(
                                    new Vector3f(1.0F, 0.0F, 0.0F), // Red
                                    1.0F                            // Size
                            ),
                            pos.x, pos.y, pos.z,
                            1,
                            0, 0, 0,
                            0
                    );
                }

            }
        }
    }



    public static HitResult updateTargetPos(LivingEntity living, AbilityInstance entry, float partialTick) {
        try {
            Vec3 start = living.getEyePosition(partialTick);

            Vec3 end = start.add(
                    EntityUtil.getLookVector(living, partialTick).scale(36)
            );

            return living.level().clip(new ClipContext(
                    start,
                    end,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    living
            ));

        }
        catch (Exception e) {
            return null;
        }
    }



}
