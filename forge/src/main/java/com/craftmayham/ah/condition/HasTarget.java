package com.craftmayham.ah.condition;

import com.google.gson.JsonObject;
import net.minecraft.world.entity.Mob;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;

public class HasTarget extends Condition {
    @Override
    public boolean active(DataContext context) {
        return (context.getLivingEntity() instanceof Mob mob && mob.getTarget() != null);
    }

    @Override
    public ConditionSerializer getSerializer() {
        return AhConditions.HAS_TARGET.get();
    }
    public static class Serializer extends ConditionSerializer {

        @Override
        public Condition make(JsonObject json) {
            return new HasTarget();
        }

        @Override
        public String getDocumentationDescription() {
            return "Checks if the entity has a target";
        }
    }
}
