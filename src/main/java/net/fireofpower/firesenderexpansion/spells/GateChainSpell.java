package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*; import io.redspace.skillcasting.cast.*; import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.skillcasting.recast.RecastInstance;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.entities.spells.ChainGrapple.EnderChainHookEntity;
import net.fireofpower.firesenderexpansion.entities.spells.ChainGrapple.EnderGrappleChain;
import net.fireofpower.firesenderexpansion.entities.spells.GateOfEnder.GatePortal;
import net.fireofpower.firesenderexpansion.registries.ItemRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;

public class GateChainSpell extends AbstractSpell {
    private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID, "gate_chain");

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(1)
            .setCooldownSeconds(60)
            .build();


    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster){
        return List.of(
                Component.translatable("ui.firesenderexpansion.numChains", getChainTripleCount(spellLevel,caster)*3),
                Component.translatable("ui.irons_spellbooks.hp", Utils.stringTruncation(getChainHealth(spellLevel, caster), 1)),
                Component.translatable("ui.irons_spellbooks.duration", Utils.timeFromTicks(getDuration(spellLevel,caster), 1))
        );
    }

    public GateChainSpell(){
        this.manaCostPerLevel = 15;
        this.baseSpellPower = 6;
        this.spellPowerPerLevel = 2;
        this.baseManaCost = 35;
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return SpellAnimations.ANIMATION_INSTANT_CAST;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundRegistry.CHARGE_CHAINS.get());
    }

    @Override
    public ResourceLocation getSpellResource() {
        return spellId;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.INSTANT;
    }

    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
        return Utils.preCastTargetHelper(level, entity, playerMagicData, this, 32, 0.15F);
    }

    public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        float radius = 4;
        if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData castTargetingData && castTargetingData.getTarget((ServerLevel) world) != null) {
            Entity targeted = castTargetingData.getTarget(world.getServer().getLevel(world.dimension()));
            radius += targeted.getBbWidth();
            for (int i = 0; i < getChainTripleCount(spellLevel,entity); i++) {
                double angle = Math.random() * 2 * Math.PI; //0-360
                for(int j = 0; j < 3; j++) {
                    double modifiedAngle = angle + j * (2*Math.PI/3);
                    Vec3 spawnPos = targeted.position().add(Math.cos(modifiedAngle) * radius, Math.random() * radius / 2, Math.sin(modifiedAngle) * radius);
                    GatePortal gate = new GatePortal(world, entity, 10);
                    gate.setPos(spawnPos);
                    Vec3 lookAngle = targeted.position().add(0, targeted.getBbHeight() / 2, 0).subtract(spawnPos);
                    float xRot = ((float) (Mth.atan2(lookAngle.horizontalDistance(), lookAngle.y) * (180F / Math.PI)) - 90.0F);
                    float yRot = ((float) (Mth.atan2(lookAngle.z, lookAngle.x) * (180F / Math.PI)) - 90);

                    EnderGrappleChain chain = new EnderGrappleChain(world, gate, targeted);
                    chain.setHealth(10);
                    chain.setLifetime(200);
                    chain.setMaxLength(getDistance(spellLevel, entity));

                    gate.setGateItem(chain);
                    gate.setLifetime(200);

                    world.addFreshEntity(gate);
                    gate.setXRot(Mth.wrapDegrees(xRot));
                    gate.setYRot(Mth.wrapDegrees(yRot));
                }
            }
        }
        super.onCast(world, spellLevel, entity, castSource, playerMagicData);
    }

    private int getChainTripleCount(int spellLevel, LivingEntity caster){
        return 2;
    }

    private float getDistance(int spellLevel, LivingEntity caster)
    {
        return 10;
    }

    private float getDuration(int spellLevel, LivingEntity caster){
        return 200;
    }

    private float getChainHealth(int spellLevel, LivingEntity entity) {
        return 15 * getEntityPowerMultiplier(entity);
    }
}
