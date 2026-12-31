package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.ironsspellbooks.spells.fire.BurningDashSpell;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.component.ComponentType;
import io.redspace.skillcasting.recast.RecastConfig;
import io.redspace.skillcasting.recast.RecastResult;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.*;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.spells.SpellDamageSource;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.damage.ScintillatingDamageSource;
import net.fireofpower.firesenderexpansion.registries.EffectRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class ScintillatingStrideSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMaxLevel(10)
            .setCooldownSeconds(10)
            .setMinRarity(SpellRarity.COMMON)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .build();

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,-1f), 1)),
                Component.translatable("ui.firesenderexpansion.force", Utils.stringTruncation(getForce(context),1)),
                Component.translatable("ui.irons_spellbooks.radius", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,-1f),1))
        );
    }

    public ScintillatingStrideSpell()
    {
        this.manaCostPerLevel = 2;
        this.baseSpellPower = 1;
        this.spellPowerPerLevel = 1;
        this.castTime = 0;
        this.baseManaCost = 20;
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
    public Optional<RecastConfig> provideRecastConfig(CastContext castContext) {
        return Optional.of(new RecastConfig(2, 100));
    }

    private float getForce(CastContext castContext) {
        return 1 + getSpellPower(castContext) * 0.1f;
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        // Replaces getDamage
        castContext.set(SkillcastingComponentTypes.DAMAGE, this.getSpellPower(castContext) * 0.5F + 5);
        // Replaces getRadius
        castContext.set(SkillcastingComponentTypes.CAST_RADIUS, Math.clamp(getSpellPower(castContext) / 10,1,3));
    }

    private void spawnParticles(LivingEntity entity)
    {
        ServerLevel level = (ServerLevel) entity.level();
        level.sendParticles(ParticleRegistry.UNSTABLE_ENDER_PARTICLE.get(), entity.getX(), entity.getY() + 1, entity.getZ(), 20, 0, 0, 0, 0.3);
    }

    @Override
    public void onCast(ServerLevel level, CastContext context) {
        if (context.getSkillcastingData().recasts().hasRecast(this)) {
            return;
        }

        if(context.entityOwner() instanceof LivingEntity entity && !entity.hasEffect(EffectRegistry.STRIDING_EFFECT)){
            Vec3 forward = context.direction();
            var vec = forward.multiply(3, 1, 3).normalize().add(0, .25, 0).scale(getForce(context));
            if (entity.onGround()) {
                entity.setPos(entity.position().add(0, 1.5, 0));
                vec.add(0, 0.25, 0);
            }
            entity.setDeltaMovement(new Vec3(
                    Mth.lerp(.75f, entity.getDeltaMovement().x, vec.x),
                    Mth.lerp(.75f, entity.getDeltaMovement().y, vec.y),
                    Mth.lerp(.75f, entity.getDeltaMovement().z, vec.z)
            ));
            entity.hurtMarked = true;
            entity.invulnerableTime = 20;

            entity.addEffect(new MobEffectInstance(EffectRegistry.STRIDING_EFFECT, 100, 1, false, false, false));
        }
    }

    @Override
    public void onRecastFinished(CastContext castContext, RecastResult recastResult) {
        if(recastResult == RecastResult.USED_ALL_RECASTS && castContext.entityOwner() instanceof LivingEntity living) {
            if(living.hasEffect(EffectRegistry.STRIDING_EFFECT)){
                //Pre-return
                for (int i = 0; i < 20; i++) {
                    spawnParticles(living);
                }
                MagicManager.spawnParticles(living.level(), new BlastwaveParticleOptions(SchoolRegistry.ENDER.get().getTargetingColor(), castContext.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,0f)),
                    castContext.position().x, castContext.position().y, castContext.position().z, 1, 0, 0, 0, 0, true);
                castContext.level().playLocalSound(castContext.position().x(), castContext.position().y(), castContext.position().z(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 15f, 1f, true);

            castContext.level().getEntitiesOfClass(LivingEntity.class, net.fireofpower.firesenderexpansion.util.Utils.cubeBoxPos(castContext.position(),castContext.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,0f)))
                    .stream().forEach(e -> {
                        if(!(castContext.entityOwner() != null && castContext.entityOwner().isAlliedTo(e) || castContext.entityOwner().is(e))) {
                            DamageSources.applyDamage(e, castContext.getOrDefault(SkillcastingComponentTypes.DAMAGE, 0f), new ScintillatingDamageSource(castContext.entityOwner()));
                        }
                    });
                living.removeEffect(EffectRegistry.STRIDING_EFFECT);
            }
        }
    }

    //On First Cast
    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        if(castContext.getSkillcastingData().recasts().hasRecast(this)) {
            return Optional.of(PlayableSound.standard(SoundEvents.FIREWORK_ROCKET_SHOOT));
        }else{
            return Optional.of(PlayableSound.standard(SoundEvents.FIREWORK_ROCKET_SHOOT));
        }
    }
}
