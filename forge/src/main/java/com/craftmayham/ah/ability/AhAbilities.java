package com.craftmayham.ah.ability;

import com.craftmayham.ah.AhMod;
import net.threetag.palladium.power.ability.Ability;
import net.threetag.palladiumcore.registry.DeferredRegister;
import net.threetag.palladiumcore.registry.RegistrySupplier;

public class AhAbilities {
    public static final DeferredRegister<Ability> ABILITIES = DeferredRegister.create(AhMod.MODID, Ability.REGISTRY);
    public static final RegistrySupplier<Ability> DoubleJump = ABILITIES.register("double_jump", DoubleJumpAbility::new);
    public static final RegistrySupplier<Ability> ShadowTravel = ABILITIES.register("shadow_travel", ShadowTravel::new);
    public static final RegistrySupplier<Ability> ShadowTp = ABILITIES.register("shadow_tp", ShadowTp::new);
    public static final RegistrySupplier<Ability> ShadowSelfTp = ABILITIES.register("shadow_self_tp", ShadowSelfTp::new);
    public static final RegistrySupplier<Ability> ShadowPortal = ABILITIES.register("shadow_portal", ShadowPortal::new);
    public static final RegistrySupplier<Ability> StealPower = ABILITIES.register("steal_power", StealPower::new);
    public static final RegistrySupplier<Ability> ParticleBeam = ABILITIES.register("particle_beam", ParticleBeam::new);

}
