package com.craftmayham.ah.entity;

import com.craftmayham.ah.AhMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, AhMod.MODID);

    public static final RegistryObject<EntityType<ShadowPortalEntity>> SHADOWPORTAL =
            ENTITY_TYPES.register("shadow_portal", ()-> EntityType.Builder.of(ShadowPortalEntity::new, MobCategory.MONSTER)
                    .sized(1.8f,1.0f).build("shadow_portal"));

    public static final RegistryObject<EntityType<HumanEntity>> HUMAN =
            ENTITY_TYPES.register("human", ()-> EntityType.Builder.of(HumanEntity::new, MobCategory.MONSTER)
                    .sized(1f,2f).build("human"));

    public static final RegistryObject<EntityType<CriminalEntity>> CRIMINAL =
            ENTITY_TYPES.register("criminal", () -> EntityType.Builder.of(CriminalEntity::new, MobCategory.MONSTER)
                    .sized(1f, 2f).build("criminal"));
    public static final RegistryObject<EntityType<BruiserCriminalEntity>> BRUISERCRIMINAL =
            ENTITY_TYPES.register("bruiser_criminal", () -> EntityType.Builder.of(BruiserCriminalEntity::new, MobCategory.MONSTER)
                    .sized(1.5f, 2.4f).build("bruiser_criminal"));
    public static final RegistryObject<EntityType<SharpShooterCriminalEntity>> SHARPSHOOTERCRIMINAL =
            ENTITY_TYPES.register("sharp_shooter_criminal", () -> EntityType.Builder.of(SharpShooterCriminalEntity::new, MobCategory.MONSTER)
                    .sized(1f, 2f).build("sharp_shooter_criminal"));
    public static final RegistryObject<EntityType<ManiacCriminalEntity>> MANIACCRIMINAL =
            ENTITY_TYPES.register("maniac_criminal", () -> EntityType.Builder.of(ManiacCriminalEntity::new, MobCategory.MONSTER)
                    .sized(1f, 2f).build("maniac_criminal"));


    public static void register(IEventBus bus) {
        ENTITY_TYPES.register(bus);
    }

}
