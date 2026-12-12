package com.craftmayham.ah.entity.shadowself;

import com.craftmayham.ah.AhMod;
import com.craftmayham.ah.client.model.Perspective;
import com.craftmayham.ah.network.ModMessages;
import com.craftmayham.ah.network.ShadowSelfPacket;
import com.craftmayham.ah.sound.ModSounds;
import com.craftmayham.ah.util.AhModProperties;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.ApiStatus;
import net.threetag.palladium.util.context.DataContext;

import static net.minecraft.client.CameraType.FIRST_PERSON;


public class ShadowSelfController {
    public static Minecraft MC = Minecraft.getInstance();
    public static ShadowSelf shadowSelf;
    private static boolean playerControlEnabled = false;
    public static boolean shadowSelfEnabled = false;
    private static long lastBlockPos = Long.MIN_VALUE;

    public static void tick(Entity player, Boolean enabled) {
        if (MC.player != player) return;
         Long blockPos = 0L;
        if (enabled) {
            if (!shadowSelfEnabled) {
                MC.options.setCameraType(FIRST_PERSON);
                shadowSelfEnabled = true;
                shadowSelf = new ShadowSelf(-420, () -> !isPlayerControlEnabled());
                moveToPlayer(player);
                shadowSelf.spawn();
                MC.setCameraEntity(shadowSelf);
            }
            blockPos = shadowSelf.blockPosition().asLong();
        }  else {
            {

                if (shadowSelfEnabled) {
                    Vec2 rotation = shadowSelf.getRotationVector();
                    player.setXRot(rotation.x);
                    player.setYRot(rotation.y);
                    shadowSelfEnabled = false;
                    shadowSelf.discard();
                    shadowSelf = null;
                    MC.setCameraEntity(player);

                }
                blockPos = player.blockPosition().asLong();

            }
        }
        if (blockPos != lastBlockPos) {
            lastBlockPos = blockPos;
            ModMessages.INSTANCE.sendToServer(
                    new ShadowSelfPacket(
                            blockPos
                    )
            );
        }

    }

    public static void playDing() {
        if (shadowSelf != null && MC.level != null) {
            MC.getSoundManager().play(
                    new SimpleSoundInstance(
                            SoundEvents.EXPERIENCE_ORB_PICKUP,
                            SoundSource.PLAYERS,
                            1.0F,
                            1.0F,
                            net.minecraft.util.RandomSource.create(),
                            shadowSelf.getX(),
                            shadowSelf.getY(),
                            shadowSelf.getZ()
                    )
            );
        }
    }

    public static void ToggleOn(Entity entity) {
        MC.setCameraEntity(entity);
    }



    @ApiStatus.Experimental
    @ApiStatus.AvailableSince("1.2.3")
    public static void moveToPlayer(Entity Player) {
        if (shadowSelf == null) {
            return;
        }
        shadowSelf.copyPosition(Player);

    }
    @ApiStatus.Experimental
    @ApiStatus.AvailableSince("1.0.0")
    public static boolean isPlayerControlEnabled() {
        return playerControlEnabled;
    }

    @ApiStatus.AvailableSince("0.2.2")
    public static boolean isEnabled() {
        return shadowSelfEnabled;
    }
    @ApiStatus.AvailableSince("0.4.0")
    public static ShadowSelf getFreeCamera() {
        return shadowSelf;
    }


}
