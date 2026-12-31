package net.fireofpower.firesenderexpansion.effects;

import io.redspace.skillcasting.registry.SkillcastingAttributes;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.effect.MagicMobEffect;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import net.acetheeldritchking.aces_spell_utils.utils.RibbonHandler;
import net.acetheeldritchking.aces_spell_utils.vfx.ribbon.RibbonConfig;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.registries.EffectRegistry;
import net.fireofpower.firesenderexpansion.util.Utils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;

@EventBusSubscriber
public class AscendedCasterEffect extends MobEffect {

    public AscendedCasterEffect() {
        super(MobEffectCategory.BENEFICIAL, Utils.rgbToInt(125,55,171));
        addAttributeModifier(AttributeRegistry.MANA_REGEN, ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID,"ascended_caster_mana_regen"), 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(AttributeRegistry.SPELL_POWER, ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID,"ascended_caster_spell_power"),0.1,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(SkillcastingAttributes.COOLDOWN_REDUCTION, ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID,"ascended_caster_cooldown_reduction"),0.1,AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        addAttributeModifier(NeoForgeMod.CREATIVE_FLIGHT, ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID,"ascended_caster_flight"),1,AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public void onEffectAdded(LivingEntity livingEntity, int amplifier) {
        super.onEffectAdded(livingEntity, amplifier);
    }

    @SubscribeEvent
    public static void preventMilk(MobEffectEvent.Remove event){
        if(event.getCure() != null && (event.getCure().equals(EffectCures.MILK) || event.getCure().equals(EffectCures.PROTECTED_BY_TOTEM))){
            if(event.getEffect().equals(EffectRegistry.ASCENDED_CASTER_EFFECT)) {
                event.setCanceled(true);
            }
        }
    }
}
