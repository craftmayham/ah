package com.craftmayham.ah.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.threetag.palladium.event.PalladiumEvents;
import net.threetag.palladium.util.property.*;
import net.threetag.palladiumcore.event.LivingEntityEvents;

public class AhModProperties {
    public static final PalladiumProperty<Integer> SKILLPOINTS = new IntegerProperty("skill_points").sync(SyncType.EVERYONE);
    public static final PalladiumProperty<String> NAME = new StringProperty("name").sync(SyncType.EVERYONE);
    public static final PalladiumProperty<String> DESCRIPTION = new StringProperty("description").sync(SyncType.EVERYONE);

    public static final PalladiumProperty<Long> SHADOWSELF = new LongProperty("Shadow_Self").sync(SyncType.EVERYONE);
    public static final PalladiumProperty<Long> PORTALPOS1 = new LongProperty("portal_position_1").sync(SyncType.EVERYONE);
    public static final PalladiumProperty<Long> PORTALPOS2 = new LongProperty("portal_position_2").sync(SyncType.EVERYONE);


    public static final PalladiumProperty<Integer> POWEROVERUSE = new IntegerProperty("power_overuse").sync(SyncType.EVERYONE);


    public static void init() {
        PalladiumEvents.REGISTER_PROPERTY.register(handler -> {
            handler.register(SKILLPOINTS, 0);
            handler.register(NAME, "example");
            handler.register(DESCRIPTION, "Where the description goes");
            handler.register(SHADOWSELF, 0L);
            handler.register(PORTALPOS1, 0L);
            handler.register(PORTALPOS2, 0L);
            handler.register(POWEROVERUSE, 0);
        });

    }
}
