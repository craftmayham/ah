package com.craftmayham.ah.ability;

import com.craftmayham.ah.entity.ModEntities;
import com.craftmayham.ah.entity.ShadowPortalEntity;
import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.threetag.palladium.power.IPowerHolder;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladium.power.ability.AbilityInstance;

import java.util.UUID;

public class ShadowPortal extends Ability {
    @Override
    public void tick(LivingEntity entity, AbilityInstance entry,
                     IPowerHolder holder, boolean enabled) {

        if (entity instanceof Player player) {
            player.displayClientMessage(
                    Component.literal(" POS1: " + AhModProperties.PORTALPOS1.get(player) + " POS 2: " + AhModProperties.PORTALPOS2.get(player)),
                    true
            );
        }
        if (enabled) {

                if (!entity.isCrouching()) {
                    DistExecutor.unsafeRunWhenOn(
                            Dist.CLIENT,
                            () -> ShadowSelfController::playDing
                    );
                }
        }
        if (entity.level().isClientSide()) return;
        if (enabled) {
            BlockPos shadowPos = BlockPos.of(
                    AhModProperties.SHADOWSELF.get(entity)
            );

            boolean ShadowSelf = entity.blockPosition().equals(shadowPos);
            if (entity instanceof Player player) {
                if (entity.isCrouching()) {
                        Long portalPos1 = AhModProperties.PORTALPOS1.get(player);
                        Long portalPos2 = AhModProperties.PORTALPOS2.get(player);
                        spawnPortal(player, portalPos1, portalPos2);
                        player.level().playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1F, 0.8F);
                } else {
                    if (ShadowSelf) {
                        AhModProperties.PORTALPOS1.set(
                                entity,
                                entity.blockPosition().asLong()
                        );
                            player.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1F, 1F);
                        entity.sendSystemMessage(
                                Component.literal("Portal 1 set for:" + AhModProperties.PORTALPOS1.get(entity)));
                    } else if (!ShadowSelf) {

                        AhModProperties.PORTALPOS2.set(
                                entity,
                                AhModProperties.SHADOWSELF.get(entity)
                        );
                        entity.sendSystemMessage(
                                Component.literal("Portal 2 set for:" + AhModProperties.PORTALPOS2.get(entity)));
                    }
                }
            }
        }
    }

    private void spawnPortal(Player player, Long portalPos1, Long portalPos2) {
        ShadowPortalEntity portal = ModEntities.SHADOWPORTAL.get().create(player.level());
        BlockPos portalBlockPos = BlockPos.of(portalPos1);
        portal.setPos(portalBlockPos.getX(), portalBlockPos.getY(), portalBlockPos.getZ());
        player.setYRot(player.getYRot());
        player.setXRot(player.getXRot());
        player.setYBodyRot(player.yBodyRot);
        player.setYHeadRot(player.yHeadRot);

        ShadowPortalEntity portal2 = ModEntities.SHADOWPORTAL.get().create(player.level());
        BlockPos portalBlockPos2 = BlockPos.of(portalPos2);
        portal2.setPos(portalBlockPos2.getX(), portalBlockPos2.getY(), portalBlockPos2.getZ());
        player.setYRot(player.getYRot());
        player.setXRot(player.getXRot());
        player.setYBodyRot(player.yBodyRot);
        player.setYHeadRot(player.yHeadRot);

        player.level().addFreshEntity(portal);
        player.level().addFreshEntity(portal2);
        portal.setDestination(portalPos2,portal2.getUUID());
        portal2.setDestination(portalPos1, portal.getUUID());
    }
}
