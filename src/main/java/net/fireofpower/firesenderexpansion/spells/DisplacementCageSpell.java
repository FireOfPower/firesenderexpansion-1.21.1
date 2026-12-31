package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
import io.redspace.skillcasting.util.RaycastBuilder;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.entities.spells.TeleportAoe;
import net.fireofpower.firesenderexpansion.registries.SoundRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class DisplacementCageSpell extends AbstractSpell {

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.radius", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,0f), 1)),
                Component.translatable("ui.irons_spellbooks.duration", Utils.timeFromTicks(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0), 1))
        );
    }

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.COMMON)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(10)
            .setCooldownSeconds(40)
            .build();

    public DisplacementCageSpell() {
        this.manaCostPerLevel = 10;
        this.baseSpellPower = 10;
        this.spellPowerPerLevel = 3;
        this.castTime = 20;
        this.baseManaCost = 40;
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
    public boolean checkPreCastConditions(CastContext castContext) {
        SkillcastingUtils.preCastTargetHelper(castContext, 0.15f);
        return true;
    }

    @Override
    public void onCast(ServerLevel world, CastContext context) {
        Vec3 spawn = null;
        LivingEntity targeted = SkillcastingUtils.getTargetedLivingEntity((ServerLevel) context.level(),context);
        if (targeted != null) {
            spawn = targeted.position();
        }
        if (spawn == null) {
            spawn = RaycastBuilder.fromCast(context,PositionAnchor.CASTING_POSITION)
                    .checkForBlocks(true)
                    .build()
                    .getLocation();
            spawn = Utils.moveToRelativeGroundLevel(world, spawn, 6);
        }


        TeleportAoe aoeEntity = new TeleportAoe(world);
        aoeEntity.setOwner(context.entityOwner());
        aoeEntity.setCircular();
        aoeEntity.setRadius(context.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,0f));
        FiresEnderExpansion.LOGGER.debug("Placed aoe entity with lifetime of {}",context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0));
        aoeEntity.setDuration(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0));
        aoeEntity.setPos(spawn);
        world.addFreshEntity(aoeEntity);

        TargetedAreaEntity visualEntity = TargetedAreaEntity.createTargetAreaEntity(world, spawn, context.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,0f), 0xcf00ff);
        visualEntity.setDuration(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0));
        visualEntity.setOwner(aoeEntity);
        visualEntity.setShouldFade(true);
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.CAST_RANGE, 32f);
        castContext.set(SkillcastingComponentTypes.CAST_RADIUS, 6f);
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, (int)(getSpellPower(castContext)) * 10);
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return SpellAnimations.ANIMATION_CHARGED_CAST;
    }

    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.DISPLACEMENT_CAGE_SPELL_CAST).toOpt();
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.standard(io.redspace.ironsspellbooks.registries.SoundRegistry.ENDER_CAST).toOpt();
    }
}
