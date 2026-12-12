package com.craftmayham.ah;

import com.craftmayham.ah.ability.AhAbilities;
import com.craftmayham.ah.client.ClientForgeEvents;
import com.craftmayham.ah.client.particle.MoonExplosion;
import com.craftmayham.ah.condition.AhConditions;
import com.craftmayham.ah.entity.*;
import com.craftmayham.ah.entity.client.HumanRenderer;
import com.craftmayham.ah.entity.client.ShadowPortalRenderer;
import com.craftmayham.ah.item.ModItems;
import com.craftmayham.ah.network.ModMessages;
import com.craftmayham.ah.saveddata.MoonTypeData;
import com.craftmayham.ah.sound.ModSounds;
import com.craftmayham.ah.util.AhModProperties;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.threetag.palladium.event.PalladiumClientEvents;
import net.threetag.palladium.event.PalladiumEvents;
import net.threetag.palladium.power.SuperpowerUtil;
import net.threetag.palladiumcore.forge.PalladiumCoreForge;
import net.threetag.palladiumcore.util.Platform;

import java.util.List;

@Mod(AhMod.MODID)
public class AhMod {
    public static final String MODID = "ah";

    public AhMod(FMLJavaModLoadingContext context) {
        // Submit our event bus to let PalladiumCore register our content on the right time
        IEventBus modEventBus = context.getModEventBus();
        PalladiumCoreForge.registerModEventBus(AhMod.MODID, modEventBus);
        if (Platform.isClient()) {
            AhModClient.init();
        }
        AhModProperties.init();
        MinecraftForge.EVENT_BUS.register(this);
        AhAbilities.ABILITIES.register();
        AhConditions.CONDITION_SERIALIZERS.register();
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModSounds.register(modEventBus);
        ModMessages.register();
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            EntityRenderers.register(ModEntities.SHADOWPORTAL.get(), ShadowPortalRenderer::new);
            EntityRenderers.register(ModEntities.CRIMINAL.get(), HumanRenderer::new);
            EntityRenderers.register(ModEntities.BRUISERCRIMINAL.get(), HumanRenderer::new);
            EntityRenderers.register(ModEntities.SHARPSHOOTERCRIMINAL.get(), HumanRenderer::new);
            EntityRenderers.register(ModEntities.MANIACCRIMINAL.get(), HumanRenderer::new);

            EntityRenderers.register(ModEntities.HUMAN.get(), HumanRenderer::new);

        }

    }

    @Mod.EventBusSubscriber(modid = AhMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public class ModEntityAttributes {

        @SubscribeEvent
        public static void registerAttributes(EntityAttributeCreationEvent event) {
            event.put(
                    ModEntities.HUMAN.get(),
                    HumanEntity.createAttributes().build()
            );
            event.put(
                    ModEntities.CRIMINAL.get(),
                    CriminalEntity.createAttributes().build()
            );
            event.put(
                    ModEntities.BRUISERCRIMINAL.get(),
                    BruiserCriminalEntity.createAttributes().build()
            );
            event.put(
                    ModEntities.SHARPSHOOTERCRIMINAL.get(),
                    SharpShooterCriminalEntity.createAttributes().build()
            );

            event.put(
                    ModEntities.MANIACCRIMINAL.get(),
                    SharpShooterCriminalEntity.createAttributes().build()
            );
        }
    }

    //make shooting guns power exclusive
   /* @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Player player = event.getEntity();

        if (player.isCrouching()) {
            String namespace = event.getItemStack()
                    .getItem()
                    .builtInRegistryHolder()
                    .key()
                    .location()
                    .getNamespace();

            if (namespace.equals("gunswithoutroses")) {
                event.setCanceled(true);
            }
            if (!player.level().isClientSide()) {
                ServerLevel level = (ServerLevel) player.level();
                MoonTypeData moonType = MoonTypeData.get(level);
                moonType.setMoonExploded(!moonType.hasMoonExploded());
            }
            }
    }
    @SubscribeEvent
    public void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();

        if (player.level().isClientSide()) return;
        ServerLevel level = (ServerLevel) player.level();
        MoonTypeData moonType = MoonTypeData.get(level);
        moonType.setMoonExploded(moonType.hasMoonExploded());
    }
    */
    public static boolean isDarkEnoughToSpawn(Level level, BlockPos pos) {
        RandomSource random = RandomSource.create(pos.asLong());
        long time = Math.floorMod(level.getDayTime(), 24000L);
        if (time >= 13000L && time < 23000L && level.getBrightness(LightLayer.BLOCK, pos) <= 0) {
            return true;
        } else {
            DimensionType dimensionType = level.dimensionType();
            int i = dimensionType.monsterSpawnBlockLightLimit();
            if (i < 15 && level.getBrightness(LightLayer.BLOCK, pos) > i) {
                return false;
            } else {
                int j = level.isThundering() ? level.getMaxLocalRawBrightness(pos, 10) : level.getMaxLocalRawBrightness(pos);

                return j <= 7;
            }
        }
    }
    public static final List<String> DEFAULT_NAMES = ImmutableList.of(
            "Notch",
            "Herobrine",
            "batman",
            "jeb_",
            "Dinnerbone",
            "Grumm",
            "fry_",
            "Viloien",
            "cutiepie2811",
            "clovercomet",
            "dynamickorean",
            "queens266",
            "_MysticSoul_"
    );
    @SubscribeEvent
            public void onAdvancementEarned(AdvancementEvent.AdvancementEarnEvent event) {
        ServerPlayer player = (ServerPlayer) event.getEntity();

        Scoreboard scoreboard = player.getScoreboard();

        Objective objective = scoreboard.getObjective("ah.skill_points");

        if (objective != null) {
            scoreboard.getOrCreatePlayerScore(
                    player.getScoreboardName(),
                    objective
            ).add(1);
        }
        player.sendSystemMessage(Component.literal("Awarded 1 skill point!"));
    }

    @SubscribeEvent
    public void onEntityAttack(LivingAttackEvent event) {
        LivingEntity entity = event.getEntity();
        Entity attacker = event.getSource().getEntity();

        if (attacker == null) return;

        if (SuperpowerUtil.hasSuperpower(entity,new ResourceLocation("ah","mob/electrified"))) {
            attacker.playSound(ModSounds.ELECTRIC_SHOCK.get(),0.8F,1F);
            attacker.hurt(attacker.damageSources().lightningBolt(),5.0F);
        }

        if (SuperpowerUtil.hasSuperpower(entity,new ResourceLocation("ah","mob/copper"))) {
            attacker.playSound(SoundEvents.COPPER_BREAK,1.0F,1F);
        }

        System.out.println(attacker.getName().getString()
                + " attacked "
                + entity.getName().getString());
    }
}
