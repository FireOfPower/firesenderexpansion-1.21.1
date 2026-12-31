package net.fireofpower.firesenderexpansion.registries;

import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.skillcasting.skill.AbstractSkill;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.spells.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

import static io.redspace.skillcasting.registry.SkillcastingRegistries.SKILL_REGISTRY;

public class SpellRegistries {
    public static final DeferredRegister<AbstractSkill> SPELLS = DeferredRegister.create(SKILL_REGISTRY, FiresEnderExpansion.MODID);


    public static void register(IEventBus eventBus) {
        SPELLS.register(eventBus);
    }

    private static <T extends AbstractSpell> DeferredHolder<AbstractSkill, T> registerSpell(String name, Supplier<T> skill) {
        return SPELLS.register(name, skill);
    }

    public static final DeferredHolder<AbstractSkill,ArcaneSliceSpell> ARCANE_SLICE = registerSpell("arcane_slice",ArcaneSliceSpell::new);
    public static final DeferredHolder<AbstractSkill,AspectOfTheShulkerSpell> ASPECT_OF_THE_SHULKER = registerSpell("aspect_of_the_shulker",AspectOfTheShulkerSpell::new);
    public static final DeferredHolder<AbstractSkill,HollowCrystalSpell> HOLLOW_CRYSTAL = registerSpell("hollow_crystal",HollowCrystalSpell::new);
    public static final DeferredHolder<AbstractSkill,DimensionalAdaptationSpell> DIMENSIONAL_ADAPTATION = registerSpell("dimensional_adaptation", DimensionalAdaptationSpell::new);
    public static final DeferredHolder<AbstractSkill,ObsidianRodSpell> OBSIDIAN_ROD = registerSpell("obsidian_rod",ObsidianRodSpell::new);
    public static final DeferredHolder<AbstractSkill,InfiniteVoidSpell> INFINITE_VOID = registerSpell("infinite_void",InfiniteVoidSpell::new);
    public static final DeferredHolder<AbstractSkill,DragonsFurySpell> DRAGONS_FURY = registerSpell("dragons_fury",DragonsFurySpell::new);
    public static final DeferredHolder<AbstractSkill,GateOfEnderSpell> GATE_OF_ENDER = registerSpell("gate_of_ender",GateOfEnderSpell::new);
    public static final DeferredHolder<AbstractSkill,DisplacementCageSpell> DISPLACEMENT_CAGE = registerSpell("displacement_cage",DisplacementCageSpell::new);
    public static final DeferredHolder<AbstractSkill,BinaryStarsSpell> BINARY_STARS = registerSpell("binary_stars",BinaryStarsSpell::new);
    public static final DeferredHolder<AbstractSkill,ScintillatingStrideSpell> SCINTILLATING_STRIDE = registerSpell("scintillating_stride",ScintillatingStrideSpell::new);
    public static final DeferredHolder<AbstractSkill,EndsRejuvenationSpell> ENDS_REJUVENATION = registerSpell("ends_rejuvenation",EndsRejuvenationSpell::new);
    public static final DeferredHolder<AbstractSkill,ChainGrappleSpell> CHAIN_GRAPPLE = registerSpell("chain_grapple",ChainGrappleSpell::new);
    public static final DeferredHolder<AbstractSkill,GateChainSpell> GATE_CHAIN = registerSpell("gate_chain",GateChainSpell::new);
}
