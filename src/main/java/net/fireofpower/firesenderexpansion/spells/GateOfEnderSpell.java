package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*; import io.redspace.skillcasting.cast.*; import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.util.RaycastBuilder;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.spells.SpellDamageSource;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.fireofpower.firesenderexpansion.Config;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.entities.spells.GateOfEnder.GatePortal;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.UnstableWeaponEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.claymore.UnstableSummonedClaymoreEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.rapier.UnstableSummonedRapierEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.sword.UnstableSummonedSwordEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class GateOfEnderSpell extends AbstractSpell {
    private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID, "gate_of_ender");

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMaxLevel(1)
            .setCooldownSeconds(60)
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .build();

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(getDamage(spellLevel,caster),1)),
                Component.translatable("ui.firesenderexpansion.radius",Utils.stringTruncation(getRadius(spellLevel,caster),1)),
                Component.translatable("ui.firesenderexpansion.numSwords",getNumSwords(spellLevel,caster))
        );
    }

    public GateOfEnderSpell(){
        this.manaCostPerLevel = 1;
        this.baseSpellPower = 15;
        this.spellPowerPerLevel = 0;
        this.castTime = 200;
        this.baseManaCost = 15;
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return FEESpellAnimations.ANIMATION_GATE_OF_ENDER_OPEN;
    }

    @Override
    public AnimationHolder getCastFinishAnimation() {
        return AnimationHolder.pass();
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
        return CastType.CONTINUOUS;
    }

    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }

    @Override
    public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
        Utils.preCastTargetHelper(level, entity, playerMagicData, this, 32, .15f, false);
        return true;
    }

    @Override
    public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
        if (playerMagicData != null && (playerMagicData.getCastDurationRemaining() + 1) % 5 == 0) {
            if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData castTargetingData && castTargetingData.getTarget((ServerLevel) level) != null) {
                //targeted function
                LivingEntity targeted = castTargetingData.getTarget(level.getServer().getLevel(level.dimension()));
                if(targeted != null){
                    int swords = getNumSwords(spellLevel,entity);
                    for (int i = 0; i < swords / 2; i++) {
                        shootTargetedSword(level, spellLevel, entity, targeted, 2 + i);
                    }
                }
            }else {
                //normal function
                int swords = getNumSwords(spellLevel, entity);
                //check for vague target (not targeted cast but looking at entity)
                var hitResult = RaycastBuilder.begin(level, entity)
                        .range(64)
                        .checkForBlocks(true)
                        .bbInflation(.15f)
                        .build();
                Entity vagueTarget = null;
                if (hitResult.getType() == HitResult.Type.ENTITY) {
                    vagueTarget = ((EntityHitResult) hitResult).getEntity();
                }
                for (int i = 0; i < swords; i++) {
                    this.shootRandomSword(level, spellLevel, entity, vagueTarget,2 + i);
                }
            }
        }
    }

    public void shootTargetedSword(Level world, int spellLevel, LivingEntity caster, LivingEntity targeted, int delay){
        //calculate spawning coordinates
        float radius = 3;
        if(targeted.getBbWidth() < targeted.getBbHeight()){
            radius += targeted.getBbHeight();
        }else{
            radius += targeted.getBbWidth();
        }
        double angle = Math.random() * 2 * Math.PI; //0-360
        Vec3 spawnPos = targeted.position().add(Math.cos(angle) * radius, Math.random() * radius ,Math.sin(angle) * radius);
        //instantiate the Gate
        GatePortal gate = new GatePortal(world,caster, delay);
        gate.setPos(spawnPos);
        Vec3 lookAngle = targeted.position().add(0,targeted.getBbHeight()/2,0).subtract(spawnPos);
        float xRot = ((float)(Mth.atan2(lookAngle.horizontalDistance(), lookAngle.y) * (180F / Math.PI)) - 90.0F);
        float yRot = ((float)(Mth.atan2(lookAngle.z, lookAngle.x) * (180F / Math.PI)) - 90);
        //Set the weapon up
        gate.setGateItem(getPrimedWeapon(world,caster,gate,getDamage(spellLevel, caster)/2));
        gate.setLifetime(20);
        world.addFreshEntity(gate);
        gate.setXRot(Mth.wrapDegrees(xRot));
        gate.setYRot(Mth.wrapDegrees(yRot));
    }

    public void shootRandomSword(Level world, int spellLevel, LivingEntity entity, @Nullable Entity vagueTarget, int delay) {
        //Calculating spawn position
        double degree = Math.random() * Math.PI * 1.5 - Math.PI * 0.25;
        double radius = Math.random() * 3 + 1;
        radius *= getRadius(spellLevel,entity) / 3;
        double xOffset = Math.cos(degree) * radius;
        double yOffset = Math.sin(degree) * radius + 2;
        double cosPsi = Math.cos(Math.toRadians(entity.getYRot()));
        double sinPsi = Math.sin(Math.toRadians(entity.getYRot()));
        double cosTheta = Math.cos(Math.toRadians(entity.getXRot()));
        double sinTheta = Math.sin(Math.toRadians(entity.getXRot()));
        Vec3 origin = entity.position().add(xOffset* cosPsi- yOffset * sinTheta * sinPsi,yOffset * cosTheta,xOffset * sinPsi + yOffset * sinTheta * cosPsi);
        //Making the gate
        GatePortal gate = new GatePortal(world,entity, delay);
        gate.setPos(origin);
        Vec3 lookAngle;
        //check for a vague target and point at it if it exists
        if(vagueTarget == null) {
            lookAngle = entity.getLookAngle();
        }else{
            lookAngle = vagueTarget.position().add(0,vagueTarget.getBbHeight()/2,0).subtract(origin);
        }
        float xRot = ((float)(Mth.atan2(lookAngle.horizontalDistance(), lookAngle.y) * (180F / Math.PI)) - 90.0F);
        float yRot = ((float)(Mth.atan2(lookAngle.z, lookAngle.x) * (180F / Math.PI)) - 90);

        gate.setGateItem(getPrimedWeapon(world,entity,gate,getDamage(spellLevel,entity)));
        gate.setLifetime(20);
        world.addFreshEntity(gate);
        gate.setXRot(Mth.wrapDegrees(xRot));
        gate.setYRot(Mth.wrapDegrees(yRot));
    }

    private UnstableWeaponEntity getPrimedWeapon(Level world, LivingEntity caster, GatePortal gate, float damage){
        UnstableWeaponEntity weapon;
        double choice = Math.random() * 3;
        if(choice < 1){
            weapon = new UnstableSummonedSwordEntity(world, caster);
        }else if (choice < 2){
            weapon = new UnstableSummonedRapierEntity(world, caster);
        }else{
            weapon = new UnstableSummonedClaymoreEntity(world, caster);
        }
        gate.setPos(gate.position().subtract(0.0,gate.getBbHeight()/2,0.0));
        weapon.setPos(gate.position().add(0,weapon.getBbHeight()/2,0));
        weapon.setDamage(damage);
        weapon.setSpeed(0.01f);
        weapon.shoot(gate.getLookAngle());
        return weapon;
    }

    private float getDamage(int spellLevel, LivingEntity entity) {
        return (float) (getSpellPower(spellLevel, entity) * 0.5);
    }

    private float getRadius(int spellLevel, LivingEntity entity){
        return (float) spellLevel / 2 + 3 * (float)Math.sqrt(getSpellPower(spellLevel,entity) * 0.25f / Math.PI);
    }

    private int getNumSwords(int spellLevel, LivingEntity caster) {
        return (int) (getSpellPower(spellLevel, caster) * 0.1) + spellLevel;
    }

    @Override
    public SpellDamageSource getDamageSource(Entity projectile, Entity attacker) {
        return super.getDamageSource(projectile, attacker);
    }

    @Override
    public boolean canBeCraftedBy(Player player) {
        return false;
    }

    @Override
    public boolean allowCrafting() {
        return false;
    }

    @Override
    public boolean allowLooting() {
        return false;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.empty();
    }
}
