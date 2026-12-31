package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.ironsspellbooks.spells.holy.DivineSmiteSpell;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.EarthquakeAoe;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.acetheeldritchking.aces_spell_utils.utils.DomeHandler;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomeConfig;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomePulse;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomeShell;
import net.acetheeldritchking.aces_spell_utils.vfx.dome.DomeWarp;
import net.acetheeldritchking.aces_spell_utils.vfx.ribbon.Easing;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class DragonsFurySpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMaxLevel(7)
            .setCooldownSeconds(15)
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .build();

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.damage", getDamageText(context)),
                Component.translatable("ui.firesenderexpansion.force", Utils.stringTruncation(getForce(context),1))
        );
    }

    public DragonsFurySpell(){
        this.manaCostPerLevel = 15;
        this.baseSpellPower = 10;
        this.spellPowerPerLevel = 5;
        this.castTime = 16;
        this.baseManaCost = 75;
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    public void onCast(ServerLevel level, CastContext context) {
        Entity caster = context.entityOwner();
        Vec3 forward = context.direction();
        Vec3 eyePos = context.position(PositionAnchor.CASTING_POSITION);
        float radius = 5f;
        float range = 1.7f;
        Vec3 smiteLocation = Utils.raycastForBlock(context.level(), eyePos, eyePos.add(forward.multiply(range, 0, range)), ClipContext.Fluid.NONE).getLocation();
        Vec3 particleLocation = context.level().clip(new ClipContext(smiteLocation, smiteLocation.add(0, -2, 0), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())).getLocation().add(0, 0.1, 0);
        MagicManager.spawnParticles(context.level(), new BlastwaveParticleOptions(SchoolRegistry.ENDER.get().getTargetingColor(), radius),particleLocation.x, particleLocation.y, particleLocation.z, 1, 0, 0, 0, 0, true);
        var entities = context.level().getEntities(caster, AABB.ofSize(smiteLocation, radius * 2, radius * 4, radius * 2));
        var damageSource = this.getDamageSource(context,true);

        EarthquakeAoe aoe = new EarthquakeAoe(level);
        aoe.moveTo(smiteLocation);
        aoe.setOwner(caster);
        aoe.setCircular();
        aoe.setRadius(6);
        aoe.setDuration(20);
        aoe.setDamage(0);
        aoe.setSlownessAmplifier(0);
        level.addFreshEntity(aoe);

        for (Entity targetEntity : entities) {
            if (targetEntity instanceof LivingEntity living && targetEntity.isPickable() && Utils.hasLineOfSight(context.level(), smiteLocation.add(0, 1, 0), targetEntity.getBoundingBox().getCenter(), true)) {
                if (DamageSources.applyDamage(targetEntity, context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f), damageSource)) {
                    handleKnockback(context, living);
                    EnchantmentHelper.doPostAttackEffects((ServerLevel) context.level(), targetEntity, damageSource);
                }
            }
        }
    }

    public void handleKnockback(CastContext context, LivingEntity targetEntity){
        Vec3 angleVector = context.position().subtract(targetEntity.position()).normalize();
        var vec = angleVector.multiply(2, 1, 2).normalize().scale(-1 * getForce(context));
        if(targetEntity instanceof ServerPlayer serverPlayer){
            serverPlayer.hurtMarked = true;
        }
        //System.out.println("Attempted to move " + targetEntity.getType()  + " vec is " + vec);
        targetEntity.setDeltaMovement(targetEntity.getDeltaMovement().add(vec));
        targetEntity.addEffect(new MobEffectInstance(MobEffectRegistry.AIRBORNE, 60, 1));
        Vec3 particleLocation = targetEntity.position();
        MagicManager.spawnParticles(context.level(), ParticleHelper.UNSTABLE_ENDER, particleLocation.x, particleLocation.y + targetEntity.getBbHeight() / 2, particleLocation.z, 50, 0, 0, 0, 0.2, false);
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.DAMAGE, getSpellPower(castContext)/4 + getAdditionalDamage(castContext.entityOwner()));
    }

    private float getForce(CastContext context) {
        return 1 + getSpellPower(context) * 0.01f;
    }

    private float getAdditionalDamage(Entity entity) {
        if (!(entity instanceof LivingEntity)) {
            return 0;
        }
        return Utils.getWeaponDamage((LivingEntity) entity);
    }

    private String getDamageText(CastContext context) {
        if (context.entityOwner() != null) {
            float weaponDamage = getAdditionalDamage(context.entityOwner());
            String plus = "";
            if (weaponDamage > 0) {
                plus = String.format(" (+%s)", Utils.stringTruncation(weaponDamage, 1));
            }
            String damage = Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f), 1);
            return damage + plus;
        }
        return "" + getSpellPower(context);
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return SpellAnimations.OVERHEAD_MELEE_SWING_ANIMATION;
    }

    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return PlayableSound.standard(SoundRegistry.DIVINE_SMITE_WINDUP).toOpt();
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return PlayableSound.standard(SoundEvents.ENDER_DRAGON_GROWL).toOpt();
    }
}
