package com.craftmayham.ah.condition;

import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.threetag.palladium.condition.Condition;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladium.util.context.DataContext;
import net.threetag.palladium.util.property.IntegerProperty;
import net.threetag.palladium.util.property.PalladiumProperty;
import net.threetag.palladium.util.property.PropertyManager;
import net.threetag.palladium.util.property.TagKeyProperty;

public class NearbyBlocks extends Condition {
    private final TagKey<Block> block;
    private final Integer distance;

    public NearbyBlocks(TagKey<Block> block, Integer distance) {
        this.block = block;
        this.distance = distance;
    }


    @Override
    public boolean active(DataContext context) {
        if (context.getLivingEntity() == null) {
            return false;
        }

        TagKey<Block> tag = this.block;
        Integer distance = this.distance;

        if (tag == null) {
            return false;
        }

        return hasNearbyBlocks(context.getLivingEntity(), distance, tag);
    }

    public static boolean hasNearbyBlocks(
            net.minecraft.world.entity.LivingEntity entity,
            int radius,
            TagKey<Block> tag
    ) {
        BlockPos center = entity.blockPosition();

        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {

                    BlockPos pos = center.offset(x, y, z);

                    if (entity.level().getBlockState(pos).is(tag)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public ConditionSerializer getSerializer() {
        return AhConditions.NEARBY_BLOCKS.get();
    }
    public static class Serializer extends ConditionSerializer {

        public static final PalladiumProperty<TagKey<Block>> BLOCKTAG = new TagKeyProperty<>("blocktag", Registries.BLOCK);
        public static final PalladiumProperty<Integer> DISTANCE = new IntegerProperty("distance");

        public Serializer() {
            this.withProperty(BLOCKTAG, null);
            this.withProperty(DISTANCE, 20);
        }

        @Override
        public Condition make(JsonObject json) {
            return new NearbyBlocks(this.getProperty(json,BLOCKTAG), this.getProperty(json,DISTANCE));
        }

        @Override
        public String getDocumentationDescription() {
            return "Checks if the entity is near a certain block";
        }
    }
}
