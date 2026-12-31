package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.component.TargetedEntitiesData;
import io.redspace.skillcasting.recast.RecastConfig;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.skillcasting.recast.RecastResult;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.acetheeldritchking.aces_spell_utils.particles.TrailParticleOptions;
import net.acetheeldritchking.aces_spell_utils.utils.TrailHandler;
import net.acetheeldritchking.aces_spell_utils.vfx.trail.TrailConfig;
import net.fireofpower.firesenderexpansion.entities.spells.BinaryStars.NovaStar.NovaStarEntity;
import net.fireofpower.firesenderexpansion.entities.spells.BinaryStars.ObsidianStar.ObsidianStarEntity;
import net.fireofpower.firesenderexpansion.registries.SoundRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


public class BinaryStarsSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMaxLevel(5)
            .setCooldownSeconds(60)
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .build();

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f), 1)),
                Component.translatable("ui.irons_spellbooks.effect_length", Utils.timeFromTicks(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0), 1))
        );
    }

    public BinaryStarsSpell()
    {
        this.manaCostPerLevel = 5;
        this.baseSpellPower = 30;
        this.spellPowerPerLevel = 10;
        this.castTime = 0;
        this.baseManaCost = 55;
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
    public boolean checkPreCastConditions(CastContext castContext) {
        return SkillcastingUtils.preCastTargetHelper(castContext, 0.15f);
    }

    @Override
    public Optional<RecastConfig> provideRecastConfig(CastContext castContext) {
        return Optional.of(new RecastConfig(2, 80));
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.CAST_RANGE, 32f);
        castContext.set(SkillcastingComponentTypes.DAMAGE, getSpellPower(castContext) * 0.15F);
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, (int)this.getSpellPower(castContext) * 2);
    }

    @Override
    public void onCast(ServerLevel level, CastContext context) {
        TargetedEntitiesData targetedData = context.getOrNull(SkillcastingComponentTypes.TARGETED_ENTITIES);
        LivingEntity targetedEntity = SkillcastingUtils.getTargetedLivingEntity((ServerLevel) context.level(), context);
        if (targetedData != null && targetedEntity != null) {
            targetedData.addTarget(targetedEntity);
        }
    }

    @Override
    public void onRecastFinished(CastContext context, RecastResult recastResult) {
        TargetedEntitiesData targetedData = context.getOrNull(SkillcastingComponentTypes.TARGETED_ENTITIES);
        if (targetedData != null) {
            List<UUID> targets = targetedData.getTargets();
            double yOffset = 2;
            double cosPsi = Math.cos(Math.toRadians(context.getYRot()));
            double sinPsi = Math.sin(Math.toRadians(context.getYRot()));
            double cosTheta = Math.cos(Math.toRadians(context.getXRot()));
            double sinTheta = Math.sin(Math.toRadians(context.getXRot()));
            for(int i = 0; i < targets.size(); i++){
                if(targets.size() == 1 || i == 0) {
                    //Fire Nova Star
                    var target = (LivingEntity) ((ServerLevel) context.level()).getEntity(targets.get(i));
                    double xOffset = 1;
                    Vec3 origin = context.position().add(xOffset* cosPsi- yOffset * sinTheta * sinPsi,yOffset * cosTheta,xOffset * sinPsi + yOffset * sinTheta * cosPsi);
                    if (target != null) {
                        NovaStarEntity novaStar = new NovaStarEntity(context.level(), context.entityOwner());
                        novaStar.setPos(origin);
                        var vec = target.getBoundingBox().getCenter().subtract(context.position()).normalize();
                        novaStar.shoot(vec,0.75f);
                        novaStar.setDamage(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f));
                        novaStar.setHomingTarget(target);
                        novaStar.setDuration(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0));
                        context.level().addFreshEntity(novaStar);
                        TrailHandler.attach(novaStar, TrailConfig.of(TrailParticleOptions.of(0xFF00FF, 1.0F), 3));
                    }
                }
                if(targets.size() == 1 || i == 1){
                    //Fire Obsidian Star
                    var target = (LivingEntity) ((ServerLevel) context.level()).getEntity(targets.get(i));
                    double xOffset = -1;
                    Vec3 origin = context.position().add(xOffset* cosPsi- yOffset * sinTheta * sinPsi,yOffset * cosTheta,xOffset * sinPsi + yOffset * sinTheta * cosPsi);
                    if (target != null) {
                        ObsidianStarEntity obsidianStar = new ObsidianStarEntity(context.level(), context.entityOwner());
                        obsidianStar.setPos(origin);
                        var vec = target.getBoundingBox().getCenter().subtract(context.position()).normalize();
                        obsidianStar.shoot(vec,0.75f);
                        obsidianStar.setDamage(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f));
                        obsidianStar.setHomingTarget(target);
                        obsidianStar.setDuration(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0));
                        context.level().addFreshEntity(obsidianStar);
                        TrailHandler.attach(obsidianStar, TrailConfig.of(TrailParticleOptions.of(0x000003, 1.0F), 3));
                    }
                }
            }
        }
    }

    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.BINARY_STARS_SPELL_CAST).toOpt();
    }
}
