package net.fireofpower.firesenderexpansion.registries;

import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.spells.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class SpellRegistries {
    public static final DeferredRegister<AbstractSpell> SPELLS = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, FiresEnderExpansion.MODID);


    public static void register(IEventBus eventBus) {
        SPELLS.register(eventBus);
    }

    public static Supplier<AbstractSpell> registerSpell(AbstractSpell spell) {
        return SPELLS.register(spell.getSpellName(), () -> spell);
    }

    public static final Supplier<AbstractSpell> ARCANE_SLICE = registerSpell(new ArcaneSliceSpell());
    public static final Supplier<AbstractSpell> ASPECT_OF_THE_SHULKER = registerSpell(new AspectOfTheShulkerSpell());
    public static final Supplier<AbstractSpell> HOLLOW_CRYSTAL = registerSpell(new HollowCrystalSpell());
    public static final Supplier<AbstractSpell> DIMENSIONAL_ADAPTATION = registerSpell(new DimensionalAdaptationSpell());
    public static final Supplier<AbstractSpell> OBSIDIAN_ROD = registerSpell(new ObsidianRodSpell());
    public static final Supplier<AbstractSpell> INFINITE_VOID = registerSpell(new InfiniteVoidSpell());
    public static final Supplier<AbstractSpell> DRAGONS_FURY = registerSpell(new DragonsFurySpell());
    public static final Supplier<AbstractSpell> GATE_OF_ENDER = registerSpell(new GateOfEnderSpell());
    public static final Supplier<AbstractSpell> DISPLACEMENT_CAGE = registerSpell(new DisplacementCageSpell());
    public static final Supplier<AbstractSpell> BINARY_STARS = registerSpell(new BinaryStarsSpell());
    public static final Supplier<AbstractSpell> SCINTILLATING_STRIDE = registerSpell(new ScintillatingStrideSpell());
    public static final Supplier<AbstractSpell> ENDS_REJUVENATION = registerSpell(new EndsRejuvenationSpell());
    public static final Supplier<AbstractSpell> CHAIN_GRAPPLE = registerSpell(new ChainGrappleSpell());
    public static final Supplier<AbstractSpell> GATE_CHAIN = registerSpell(new GateChainSpell());
}
