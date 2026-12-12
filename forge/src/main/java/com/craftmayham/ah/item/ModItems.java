package com.craftmayham.ah.item;

import com.craftmayham.ah.AhMod;
import com.craftmayham.ah.entity.ModEntities;
import com.craftmayham.ah.item.gunswithoutroses.QuirkDestroyingBullet;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, AhMod.MODID);

    public static final RegistryObject<Item> QUIRK_DESTROYING_BULLET = ITEMS.register("quirk_destroying_bullet",
            () -> new QuirkDestroyingBullet(new Item.Properties(), 2));

    public static final RegistryObject<Item> CRIMINAL_SPAWN_EGG =
            ITEMS.register("criminal_spawn_egg",
                    () -> new ForgeSpawnEggItem(
                            ModEntities.CRIMINAL,
                            0x5B4025, // Primary color
                            0xFFA500, // Secondary color
                            new Item.Properties()
                    )
            );

    public static final RegistryObject<Item> BRUISER_SPAWN_EGG =
            ITEMS.register("bruiser_spawn_egg",
                    () -> new ForgeSpawnEggItem(
                            ModEntities.BRUISERCRIMINAL,
                            0x5B1025, // Primary color
                            0xFFA100, // Secondary color
                            new Item.Properties()
                    )
            );

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
