package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.recast.RecastConfig;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.*;
import io.redspace.skillcasting.summon.SummonManager;
import net.acetheeldritchking.aces_spell_utils.utils.DomeHandler;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomeConfig;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomePulse;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomeShell;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomeWarp;
import net.acetheeldritchking.aces_spell_utils.vfx.ribbon.Easing;
import net.fireofpower.firesenderexpansion.entities.spells.MagicEndCrystal.MagicEndCrystal;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class EndsRejuvenationSpell extends AbstractSpell {

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.duration", Utils.timeFromTicks(getDuration(context), 1)),
                Component.translatable("ui.irons_spellbooks.summon_count", context.getOrDefault(SkillcastingComponentTypes.SUMMON_COUNT,-1)),
                Component.translatable("ui.irons_spellbooks.hp", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.SUMMON_HEALTH,-1f),1))
        );
    }

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMaxLevel(3)
            .setCooldownSeconds(180)
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .build();

    public EndsRejuvenationSpell(){
        this.manaCostPerLevel = 50;
        this.baseSpellPower = 100;
        this.spellPowerPerLevel = 50;
        this.castTime = 40;
        this.baseManaCost = 150;
    }

    @Override
    public void onCast(ServerLevel level, CastContext castContext) {
        if (castContext.getSkillcastingData().recasts().hasRecast(this)) {
            return;
        }
        if (castContext.entityOwner() == null) {
            return;
        }
        int count = castContext.getOrDefault(SkillcastingComponentTypes.SUMMON_COUNT, 0);
        for (int i = 0; i < count; i++) {
            MagicEndCrystal crystal = new MagicEndCrystal(level);

            Vec3 spawnPos = castContext.position().add(Utils.getRandomScaled(5) + 5, 1, Utils.getRandomScaled(5) + 5);
            float yDifference = (float) (Utils.findRelativeGroundLevel(level, spawnPos, 3) - castContext.position().y());
            crystal.moveTo(spawnPos.add(0,yDifference,0));

            crystal.setOwner(castContext.entityOwner());

            crystal.getAttribute(Attributes.MAX_HEALTH).setBaseValue(castContext.getOrDefault(SkillcastingComponentTypes.SUMMON_HEALTH, 10f));
            crystal.setHealth(crystal.getMaxHealth());

            SummonManager.summon(castContext, crystal, getDuration(castContext));

            DomeHandler.trigger(level, crystal.position().add(0,crystal.getBbHeight()/2.0,0), new DomeConfig(2f,10,1f, Easing.EASE_OUT_QUAD, DomeShell.of(0xFF00FF), DomePulse.of(), DomeWarp.of()));
        }
    }

    @Override
    public Optional<RecastConfig> provideRecastConfig(CastContext castContext) {
        return Optional.of(new RecastConfig(2, getDuration(castContext)));
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.SUMMON_COUNT, castContext.getSkillLevel());
        castContext.set(SkillcastingComponentTypes.SUMMON_HEALTH, getSpellPower(castContext) * 0.1f);
    }

    public int getDuration(CastContext context){
        return (int) getSpellPower(context);
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return SpellAnimations.TOUCH_GROUND_ANIMATION;
    }

    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundEvents.AMETHYST_BLOCK_CHIME));
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundEvents.ENDER_DRAGON_FLAP));
    }
}
