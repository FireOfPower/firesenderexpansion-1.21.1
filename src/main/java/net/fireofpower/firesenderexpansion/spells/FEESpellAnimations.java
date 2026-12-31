package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.spells.SpellAnimations;
import io.redspace.skillcasting.animation.AnimationHolder;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.minecraft.resources.ResourceLocation;

public class FEESpellAnimations {
    public static ResourceLocation ANIMATION_RESOURCE = ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID, "animation");

    private static AnimationHolder defaultFile(ResourceLocation resourceLocation) {
        return new AnimationHolder(ANIMATION_RESOURCE, resourceLocation);
    }

    private static AnimationHolder defaultFile(ResourceLocation resourceLocation, boolean animatesLegs) {
        return new AnimationHolder(ANIMATION_RESOURCE, resourceLocation, animatesLegs);
    }

    public static final AnimationHolder ANIMATION_HOLLOW_CRYSTAL_CHARGE = defaultFile(FiresEnderExpansion.id("hollow_crystal_charge"));// new AnimationHolder(FiresEnderExpansion.MODID + ":hollow_crystal_charge", true);
    public static final AnimationHolder ANIMATION_HOLLOW_CRYSTAL_CAST = defaultFile(FiresEnderExpansion.id("hollow_crystal_cast"));//new AnimationHolder(FiresEnderExpansion.MODID + ":hollow_crystal_cast", true);
    public static final AnimationHolder ANIMATION_INFINITE_VOID_CAST = defaultFile(FiresEnderExpansion.id("infinite_void_cast"));//new AnimationHolder(FiresEnderExpansion.MODID + ":infinite_void_cast", true);
    public static final AnimationHolder ANIMATION_GATE_OF_ENDER_OPEN = defaultFile(FiresEnderExpansion.id("gate_of_end_open"));//new AnimationHolder(FiresEnderExpansion.MODID +":gate_of_end_open",true);
}
