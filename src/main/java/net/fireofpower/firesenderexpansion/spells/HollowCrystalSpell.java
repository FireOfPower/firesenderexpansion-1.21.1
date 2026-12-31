package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.recast.RecastConfig;
import io.redspace.skillcasting.recast.RecastManager;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.data.CameraShakeData;
import io.redspace.ironsspellbooks.data.CameraShakeManager;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.skillcasting.recast.RecastResult;
import net.acetheeldritchking.aces_spell_utils.utils.ChromaticAberrationHandler;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.entities.spells.HollowCrystal.HollowCrystal;
import net.fireofpower.firesenderexpansion.network.SyncFinalCastPacket;
import net.fireofpower.firesenderexpansion.registries.EffectRegistry;
import net.fireofpower.firesenderexpansion.registries.ItemRegistry;
import net.fireofpower.firesenderexpansion.registries.SpellRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Optional;


public class HollowCrystalSpell extends AbstractSpell {

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.firesenderexpansion.hollow_crystal_damage", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f) * context.getSkillLevel(),1)),
                Component.translatable("ui.firesenderexpansion.charge_count", context.getSkillLevel())
        );
    }

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(5)
            .setCooldownSeconds(30)
            .build();

    public HollowCrystalSpell()
    {
        this.manaCostPerLevel = 25;
        this.baseSpellPower = 20;
        this.spellPowerPerLevel = 5;
        this.castTime = 30;
        this.baseManaCost = 55;
    }

    @Override
    public void onCast(ServerLevel level, CastContext context) {
        if (context.getSkillcastingData().recasts().hasRecast(this)) {
            return;
        }
        if(context.entityOwner() instanceof LivingEntity living){
            if(living.hasEffect((EffectRegistry.HOLLOW_CRYSTAL_EFFECT))) {
                if (living.isCrouching() && living instanceof ServerPlayer serverPlayer && net.fireofpower.firesenderexpansion.util.Utils.hasCurio(serverPlayer, ItemRegistry.CRYSTAL_HEART.get())) {
                    handleFiring(context, false);
                } else {
                    living.addEffect(new MobEffectInstance(EffectRegistry.HOLLOW_CRYSTAL_EFFECT, 400, living.getEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT).getAmplifier() + 1, false, false, true));
                }
            }else{
                if(context.getSkillLevel() > 1) {
                    living.addEffect(new MobEffectInstance(EffectRegistry.HOLLOW_CRYSTAL_EFFECT, 400, 1, false, false, true));
                }else{
                    handleFiring(context,true);
                }
            }
        }
    }

    @Override
    public Optional<RecastConfig> provideRecastConfig(CastContext castContext) {
        return Optional.of(new RecastConfig(castContext.getSkillLevel(), 400));
    }

    @Override
    public void onRecastFinished(CastContext context, RecastResult recastResult) {
        if(recastResult == RecastResult.USED_ALL_RECASTS && !context.level().isClientSide()) {
            handleFiring(context,false);
        }
    }

    private void handleFiring(CastContext context, boolean fireWithoutEffect){
        RecastManager manager = context.getSkillcastingData().recasts();
        if(manager.hasRecast(this)){
            manager.removeRecast(context.caster(),SpellRegistries.HOLLOW_CRYSTAL.get().holder(), RecastResult.USED_ALL_RECASTS);
            //do I need to do anything to sync here?
        }
        int chargeMult = context.entityOwner() instanceof LivingEntity living && living.hasEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT) ? living.getEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT).getAmplifier() : 0;
        chargeMult = fireWithoutEffect && chargeMult == 0 ? 1 : chargeMult;
        if (chargeMult > 0) {
            //animation (Needs to be updated)
            if(context.entityOwner() instanceof ServerPlayer server) {
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(context.entityOwner(), new SyncFinalCastPacket(server.getUUID(), SpellRegistries.HOLLOW_CRYSTAL.toString(), false));
            }

            //actual casting it
            if(context.entityOwner() instanceof LivingEntity living) {
                living.addEffect(new MobEffectInstance(EffectRegistry.LOCKED_CAMERA_EFFECT, 20, 1, true, false));
            }
            HollowCrystal hollowCrystal = new HollowCrystal(context.level(), context.entityOwner() instanceof LivingEntity living ? living : null);
            hollowCrystal.setPos(context.position(PositionAnchor.CASTING_POSITION_CENTER).subtract(0,hollowCrystal.getBbHeight() /2,0).add(context.direction().normalize().scale(2.5)));
            hollowCrystal.setDamage(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f)
                    * Math.max(1,context.entityOwner() instanceof LivingEntity living && living.hasEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT)? living.getEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT).getAmplifier() : 0));
            //hollowCrystal.setDeltaMovement(0,0,0);
            hollowCrystal.setDelay(20);

            List<ServerPlayer> serverPlayers = context.level().getEntitiesOfClass(ServerPlayer.class, hollowCrystal.getBoundingBox().inflate(5.5F * 2));
            for (ServerPlayer player : serverPlayers)
            {
                ChromaticAberrationHandler.trigger(player,0.75f,20);
                CameraShakeManager.addCameraShake(new CameraShakeData(hollowCrystal.level(), 20 + (int) 8.5F, hollowCrystal.position(), 8.5F * 2));
            }

            if(context.entityOwner() instanceof LivingEntity living) {
                living.removeEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT);
            }
            context.level().addFreshEntity(hollowCrystal);
            hollowCrystal.setXRot(context.getXRot());
            hollowCrystal.xRotO = context.getXRot();
            hollowCrystal.setYRot(context.getYRot());
            hollowCrystal.yRotO = context.getYRot();
        }
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        // Replaces getDamage
        castContext.set(SkillcastingComponentTypes.DAMAGE, 15 * getSpellPower(castContext)/50);
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return FEESpellAnimations.ANIMATION_HOLLOW_CRYSTAL_CHARGE;
    }

    @Override
    public AnimationHolder provideCastFinishAnimation(CastContext castContext) {
//        if (castContext.getSkillcastingData().recasts().get(SpellRegistries.HOLLOW_CRYSTAL) != null && castContext.getSkillcastingData().recasts().get(SpellRegistries.HOLLOW_CRYSTAL).remainingCasts() == 1){
//            return FEESpellAnimations.ANIMATION_HOLLOW_CRYSTAL_CAST;
//        }else if (castContext.entityOwner() instanceof Player player && net.fireofpower.firesenderexpansion.util.Utils.hasCurio(player,ItemRegistry.CRYSTAL_HEART.get()) && player.isCrouching()){
//            return FEESpellAnimations.ANIMATION_HOLLOW_CRYSTAL_CAST;
//        }else{
            return AnimationHolder.pass();
        //}
    }

    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundEvents.END_PORTAL_FRAME_FILL));
    }
}
