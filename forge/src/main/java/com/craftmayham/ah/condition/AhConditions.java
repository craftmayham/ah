package com.craftmayham.ah.condition;

import com.craftmayham.ah.AhMod;
import net.threetag.palladium.condition.ConditionSerializer;
import net.threetag.palladiumcore.registry.DeferredRegister;
import net.threetag.palladiumcore.registry.RegistrySupplier;

public class AhConditions {
    public static final DeferredRegister<ConditionSerializer> CONDITION_SERIALIZERS = DeferredRegister.create(AhMod.MODID, ConditionSerializer.REGISTRY);
    public static final RegistrySupplier<ConditionSerializer> SHADOW_SELF_BRIGHTNESS = CONDITION_SERIALIZERS.register("shadow_self_brightness", ShadowSelfBrightness.Serializer::new);
    public static final RegistrySupplier<ConditionSerializer> HAS_TARGET = CONDITION_SERIALIZERS.register("has_target", HasTarget.Serializer::new);
    public static final RegistrySupplier<ConditionSerializer> NEARBY_BLOCKS = CONDITION_SERIALIZERS.register("nearby_blocks", NearbyBlocks.Serializer::new);

}
