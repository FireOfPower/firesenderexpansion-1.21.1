package net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.javelin;

import io.redspace.ironsspellbooks.IronsSpellbooks;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.UnstableWeaponEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class UnstableSummonedJavelinModel extends GeoModel<UnstableWeaponEntity> {
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID, "textures/entity/ender_spear.png");
    public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID, "geo/entity/ender_spear.geo.json");
    public static final ResourceLocation ANIMATIONS = ResourceLocation.fromNamespaceAndPath(IronsSpellbooks.MODID, "animations/summoned_weapon_animations.json");

    @Override
    public ResourceLocation getModelResource(UnstableWeaponEntity animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(UnstableWeaponEntity animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(UnstableWeaponEntity animatable) {
        return ANIMATIONS;
    }
}