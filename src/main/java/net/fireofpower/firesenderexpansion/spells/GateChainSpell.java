package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.fireofpower.firesenderexpansion.entities.spells.ChainGrapple.EnderGrappleChain;
import net.fireofpower.firesenderexpansion.entities.spells.GateOfEnder.GatePortal;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class GateChainSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(1)
            .setCooldownSeconds(60)
            .build();


    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context){
        return List.of(
                Component.translatable("ui.firesenderexpansion.numChains", context.getOrDefault(SkillcastingComponentTypes.PROJECTILE_COUNT,0)*3),
                Component.translatable("ui.irons_spellbooks.hp", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.CONSTRUCT_HEALTH,0f), 1)),
                Component.translatable("ui.irons_spellbooks.duration", Utils.timeFromTicks(getDuration(context), 1))
        );
    }

    public GateChainSpell(){
        this.manaCostPerLevel = 15;
        this.baseSpellPower = 6;
        this.spellPowerPerLevel = 2;
        this.baseManaCost = 35;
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

    public void onCast(ServerLevel world, CastContext context) {
        float radius = 4;
        LivingEntity targeted = SkillcastingUtils.getTargetedLivingEntity((ServerLevel) context.level(),context);
        if (targeted != null) {
            radius += targeted.getBbWidth();
            int chainTripleCount = context.getOrDefault(SkillcastingComponentTypes.PROJECTILE_COUNT,0);
            for (int i = 0; i < chainTripleCount; i++) {
                double angle = Math.random() * 2 * Math.PI; //0-360
                for(int j = 0; j < 3; j++) {
                    double modifiedAngle = angle + j * (2*Math.PI/3);
                    Vec3 spawnPos = targeted.position().add(Math.cos(modifiedAngle) * radius, Math.random() * radius / 2, Math.sin(modifiedAngle) * radius);
                    GatePortal gate = new GatePortal(world, context.entityOwner(), 10);
                    gate.setPos(spawnPos);
                    Vec3 lookAngle = targeted.position().add(0, targeted.getBbHeight() / 2, 0).subtract(spawnPos);
                    float xRot = ((float) (Mth.atan2(lookAngle.horizontalDistance(), lookAngle.y) * (180F / Math.PI)) - 90.0F);
                    float yRot = ((float) (Mth.atan2(lookAngle.z, lookAngle.x) * (180F / Math.PI)) - 90);

                    EnderGrappleChain chain = new EnderGrappleChain(world, gate, targeted);
                    chain.setHealth(10);
                    chain.setLifetime(200);
                    chain.setMaxLength(getDistance(context));

                    gate.setGateItem(chain);
                    gate.setLifetime(200);

                    world.addFreshEntity(gate);
                    gate.setXRot(Mth.wrapDegrees(xRot));
                    gate.setYRot(Mth.wrapDegrees(yRot));
                }
            }
        }
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.CAST_RANGE, 16f);
        castContext.set(SkillcastingComponentTypes.PROJECTILE_COUNT, 2);
        castContext.set(SkillcastingComponentTypes.CONSTRUCT_HEALTH, 15 * getSpellPower(castContext));
    }

    private float getDistance(CastContext context) {
        return 10;
    }

    private float getDuration(CastContext context){
        return 200;
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return FEESpellAnimations.ANIMATION_GATE_OF_ENDER_OPEN;
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundRegistry.CHARGE_CHAINS));
    }
}
