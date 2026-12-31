package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.effect.ChargeEffect;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.ironsspellbooks.spells.ender.EchoingStrikesSpell;
import io.redspace.ironsspellbooks.spells.lightning.ChargeSpell;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.registries.EffectRegistry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;


public class AspectOfTheShulkerSpell extends AbstractSpell {

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.effect_length", Utils.timeFromTicks(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0), 1))
        );
    }

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(5)
            .setCooldownSeconds(80)
            .build();

    public AspectOfTheShulkerSpell()
    {
        this.manaCostPerLevel = 25;
        this.baseSpellPower = 10;
        this.spellPowerPerLevel = 4;
        this.castTime = 0;
        this.baseManaCost = 55;
    }

    @Override
    public void onCast(ServerLevel level, CastContext context) {
        if(context.entityOwner() instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(EffectRegistry.ASPECT_OF_THE_SHULKER_EFFECT, context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, 0), 0, false, false, true));
            BlockState state = Blocks.SHULKER_BOX.defaultBlockState();
            MagicManager.spawnParticles(level, new BlockParticleOption(ParticleTypes.BLOCK,state), context.position(PositionAnchor.BOTTOM_CENTER).x, context.position(PositionAnchor.BOTTOM_CENTER).y, context.position(PositionAnchor.BOTTOM_CENTER).z, 20, 0.1, 0.1, 0.1, 0.1, false);
        }
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, (int)getSpellPower(castContext) * 15);
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return SpellAnimations.SELF_CAST_ANIMATION;
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.standard(SoundEvents.SHULKER_AMBIENT).toOpt();
    }
}
