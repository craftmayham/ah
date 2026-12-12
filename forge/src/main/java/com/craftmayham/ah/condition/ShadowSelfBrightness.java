package com.craftmayham.ah.condition;

import com.craftmayham.ah.AhMod;
import com.craftmayham.ah.ability.ShadowTravel;
import com.craftmayham.ah.entity.shadowself.ShadowSelf;
import com.craftmayham.ah.entity.shadowself.ShadowSelfController;
import com.craftmayham.ah.util.AhModProperties;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;

public class ShadowSelfBrightness extends Condition {

    @Override
    public boolean active(DataContext context) {
        BlockPos shadowPos = BlockPos.of(
                AhModProperties.SHADOWSELF.get(context.getPlayer())
        );
        return AhMod.isDarkEnoughToSpawn(context.getLevel(), shadowPos) && AhMod.isDarkEnoughToSpawn(context.getLevel(), context.getPlayer().blockPosition()) && !context.getPlayer().isOnPortalCooldown() && context.getPlayer().distanceToSqr(
                shadowPos.getX() + 0.5,
                shadowPos.getY() + 0.5,
                shadowPos.getZ() + 0.5
        ) <= 14400;
        }

    @Override
    public ConditionSerializer getSerializer() {
        return AhConditions.SHADOW_SELF_BRIGHTNESS.get();
    }
    public static class Serializer extends ConditionSerializer {

        @Override
        public Condition make(JsonObject json) {
            return new ShadowSelfBrightness();
        }

        @Override
        public String getDocumentationDescription() {
            return "Checks if the ShadowStep ability is able to be used";
        }
    }
}
