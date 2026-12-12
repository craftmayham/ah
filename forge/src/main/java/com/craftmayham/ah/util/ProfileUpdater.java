package com.craftmayham.ah.util;

import com.craftmayham.ah.entity.HumanEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Queue;

public class ProfileUpdater {

    private static final Queue<HumanEntity> entities = new ArrayDeque<>();
    @Nullable
    private static Thread thread;

    public static void updateProfile(HumanEntity entity) {
        entities.add(entity);

        if (thread == null || thread.getState() == Thread.State.TERMINATED) {
            thread = new Thread(() -> {
                while (!entities.isEmpty()) {
                    HumanEntity mob = entities.remove();
                    if (mob != null) {
                        SkullBlockEntity.updateGameprofile(mob.getProfile(), mob::setProfile);
                    }
                }
            });
            thread.start();
        }
    }

}
