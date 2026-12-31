package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.AttributeRegistry;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class ArcaneSliceSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.RARE)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(3)
            .setCooldownSeconds(35)
            .build();


    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context){
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f), 1))
        );
    }

    public ArcaneSliceSpell(){
        this.manaCostPerLevel = 15;
        this.baseSpellPower = 12;
        this.spellPowerPerLevel = 3;
        this.castTime = 0;
        this.baseManaCost = 75;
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
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.CAST_RANGE, 32f);
        if(castContext.level().isClientSide()){
            castContext.set(SkillcastingComponentTypes.DAMAGE, (float) (getSpellPower(castContext) * 0.77));
            return;
        }
        LivingEntity targeted = SkillcastingUtils.getTargetedLivingEntity((ServerLevel) castContext.level(), castContext);
        if (targeted instanceof ServerPlayer player) {
            MagicData magicData = MagicData.get(player);
            double maxMana = targeted.getAttributeValue(AttributeRegistry.MAX_MANA);
            if (maxMana > 0) {
                castContext.set(SkillcastingComponentTypes.DAMAGE, (float) (getSpellPower(castContext) * 0.77 * (1.5f - (magicData.getMana() / maxMana) / 2)));
            }
        }else{
            castContext.set(SkillcastingComponentTypes.DAMAGE, (float) (getSpellPower(castContext) * 0.77));
        }
    }

    public void onCast(ServerLevel world, CastContext context) {
        LivingEntity targeted = SkillcastingUtils.getTargetedLivingEntity((ServerLevel) context.level(), context);
        if (targeted != null) {
            double degree = Math.PI / (Math.random() * 2 + 4);
            if(Math.random() < 0.5){
                degree *= -1;
            }
            double cosPsi = Math.cos(Math.toRadians(context.getYRot()));
            double sinPsi = Math.sin(Math.toRadians(context.getYRot()));
            double cosTheta = Math.cos(Math.toRadians(context.getXRot()));
            double sinTheta = Math.sin(Math.toRadians(context.getXRot()));
            for(int i = -20; i < 20; i++) {
                double radius = i * 0.1;
                double xOffset = Math.cos(degree) * radius;
                double yOffset = Math.sin(degree) * radius;
                Vec3 origin = targeted.position().add(xOffset * cosPsi - yOffset * sinTheta * sinPsi, yOffset * cosTheta, xOffset * sinPsi + yOffset * sinTheta * cosPsi);
                world.sendParticles(ParticleRegistry.UNSTABLE_ENDER_PARTICLE.get(), origin.x, origin.y + targeted.getBbHeight()/2, origin.z,1,0,0,0,0);
            }
            DamageSources.applyDamage(targeted,context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f),this.getDamageSource(context,true));
        }
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.ECHOING_STRIKE).toOpt();
    }

    @Override
    public AnimationHolder provideCastFinishAnimation(CastContext castContext) {
        return SpellAnimations.ONE_HANDED_HORIZONTAL_SWING_ANIMATION;
    }
}
