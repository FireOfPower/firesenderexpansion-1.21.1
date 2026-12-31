package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.skillcasting.util.RaycastBuilder;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.skillcasting.util.SkillcastingUtils;
import net.fireofpower.firesenderexpansion.entities.spells.GateOfEnder.GatePortal;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.UnstableWeaponEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.claymore.UnstableSummonedClaymoreEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.rapier.UnstableSummonedRapierEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.sword.UnstableSummonedSwordEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class GateOfEnderSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMaxLevel(1)
            .setCooldownSeconds(60)
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .build();

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f),1)),
                Component.translatable("ui.firesenderexpansion.radius",Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,0f),1)),
                Component.translatable("ui.firesenderexpansion.numSwords",context.getOrDefault(SkillcastingComponentTypes.PROJECTILE_COUNT,0))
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
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.CONTINUOUS;
    }

    public void onCast(ServerLevel level, CastContext context) {}

    @Override
    public boolean checkPreCastConditions(CastContext castContext) {
        SkillcastingUtils.preCastTargetHelper(castContext, 0.15f);
        return true;
    }

    @Override
    public void onServerCastTick(CastContext context) {
        if ((context.getSkillcastingData().getActiveCast().remainingTicks(context.level().getGameTime()) - 1) % 5 == 0) {
            LivingEntity targeted = SkillcastingUtils.getTargetedLivingEntity((ServerLevel) context.level(),context);
            if (targeted != null) {
                //targeted function
                int swords = context.getOrDefault(SkillcastingComponentTypes.PROJECTILE_COUNT,0);
                swords /= 2;
                for (int i = 0; i < swords; i++) {
                    shootTargetedSword(context, 2 + i);
                }
            }else {
                //normal function
                int swords = context.getOrDefault(SkillcastingComponentTypes.PROJECTILE_COUNT,0);
                //check for vague target (not targeted cast but looking at entity)
                var hitResult = RaycastBuilder.fromCast(context,PositionAnchor.CASTING_POSITION)
                        .checkForBlocks(true)
                        .bbInflation(.15f)
                        .build();
                Entity vagueTarget = null;
                if (hitResult.getType() == HitResult.Type.ENTITY) {
                    vagueTarget = ((EntityHitResult) hitResult).getEntity();
                }
                for (int i = 0; i < swords; i++) {
                    this.shootRandomSword(context, vagueTarget,2 + i);
                }
            }
        }
    }

    public void shootTargetedSword(CastContext context, int delay){
        LivingEntity targeted = SkillcastingUtils.getTargetedLivingEntity((ServerLevel) context.level(),context);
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
        GatePortal gate = new GatePortal(context.level(),context.entityOwner(), delay);
        gate.setPos(spawnPos);
        Vec3 lookAngle = targeted.position().add(0,targeted.getBbHeight()/2,0).subtract(spawnPos);
        float xRot = ((float)(Mth.atan2(lookAngle.horizontalDistance(), lookAngle.y) * (180F / Math.PI)) - 90.0F);
        float yRot = ((float)(Mth.atan2(lookAngle.z, lookAngle.x) * (180F / Math.PI)) - 90);
        //Set the weapon up
        gate.setGateItem(getPrimedWeapon(context,gate));
        gate.setLifetime(20);
        context.level().addFreshEntity(gate);
        gate.setXRot(Mth.wrapDegrees(xRot));
        gate.setYRot(Mth.wrapDegrees(yRot));
    }

    public void shootRandomSword(CastContext context, @Nullable Entity vagueTarget, int delay) {
        //Calculating spawn position
        double degree = Math.random() * Math.PI * 1.5 - Math.PI * 0.25;
        double radius = Math.random() * 3 + 1;
        radius *= context.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,0f) / 3;
        double xOffset = Math.cos(degree) * radius;
        double yOffset = Math.sin(degree) * radius + 2;
        double cosPsi;
        double sinPsi;
        double cosTheta;
        double sinTheta;
        Vec3 origin;
        if(context.entityOwner() != null){
            cosPsi = Math.cos(Math.toRadians(context.entityOwner().getYRot()));
            sinPsi = Math.sin(Math.toRadians(context.entityOwner().getYRot()));
            cosTheta = Math.cos(Math.toRadians(context.entityOwner().getXRot()));
            sinTheta = Math.sin(Math.toRadians(context.entityOwner().getXRot()));
            origin = context.entityOwner().position().add(xOffset* cosPsi- yOffset * sinTheta * sinPsi,yOffset * cosTheta,xOffset * sinPsi + yOffset * sinTheta * cosPsi);
        }else{
            cosPsi = Math.cos(Math.toRadians(context.getYRot()));
            sinPsi = Math.sin(Math.toRadians(context.getYRot()));
            cosTheta = Math.cos(Math.toRadians(context.getXRot()));
            sinTheta = Math.sin(Math.toRadians(context.getXRot()));
            origin = context.position().add(xOffset* cosPsi- yOffset * sinTheta * sinPsi,yOffset * cosTheta,xOffset * sinPsi + yOffset * sinTheta * cosPsi);
        }
        //Making the gate
        GatePortal gate = new GatePortal(context.level(),context.entityOwner(), delay);
        gate.setPos(origin);
        Vec3 lookAngle;
        //check for a vague target and point at it if it exists
        if(vagueTarget == null) {
            lookAngle = context.direction();
        }else{
            lookAngle = vagueTarget.position().add(0,vagueTarget.getBbHeight()/2,0).subtract(origin);
        }
        float xRot = ((float)(Mth.atan2(lookAngle.horizontalDistance(), lookAngle.y) * (180F / Math.PI)) - 90.0F);
        float yRot = ((float)(Mth.atan2(lookAngle.z, lookAngle.x) * (180F / Math.PI)) - 90);

        gate.setGateItem(getPrimedWeapon(context,gate));
        gate.setLifetime(20);
        context.level().addFreshEntity(gate);
        gate.setXRot(Mth.wrapDegrees(xRot));
        gate.setYRot(Mth.wrapDegrees(yRot));
    }

    private UnstableWeaponEntity getPrimedWeapon(CastContext context, GatePortal gate){
        UnstableWeaponEntity weapon;
        double choice = Math.random() * 3;
        if(choice < 1){
            weapon = new UnstableSummonedSwordEntity(context.level(), context.entityOwner());
        }else if (choice < 2){
            weapon = new UnstableSummonedRapierEntity(context.level(), context.entityOwner());
        }else{
            weapon = new UnstableSummonedClaymoreEntity(context.level(), context.entityOwner());
        }
        gate.setPos(gate.position().subtract(0.0,gate.getBbHeight()/2,0.0));
        weapon.setPos(gate.position().add(0,weapon.getBbHeight()/2,0));
        weapon.setDamage(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f));
        weapon.setSpeed(0.01f);
        weapon.shoot(gate.getLookAngle(),weapon.getSpeed());
        return weapon;
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.CAST_RANGE, 32f);
        // Replaces getDamage
        castContext.set(SkillcastingComponentTypes.DAMAGE, getSpellPower(castContext) * 0.5f);
        // Replaces getRadius
        castContext.set(SkillcastingComponentTypes.CAST_RADIUS, (float) castContext.getSkillLevel() / 2 + 3 * (float)Math.sqrt(getSpellPower(castContext) * 0.25f / Math.PI));
        // Replaces getNumSwords
        castContext.set(SkillcastingComponentTypes.PROJECTILE_COUNT, (int)(getSpellPower(castContext) * 0.1) + castContext.getSkillLevel());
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
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return FEESpellAnimations.ANIMATION_GATE_OF_ENDER_OPEN;
    }
}
