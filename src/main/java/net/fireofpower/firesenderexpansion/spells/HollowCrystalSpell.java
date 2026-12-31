package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*; import io.redspace.skillcasting.cast.*; import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.data.CameraShakeData;
import io.redspace.ironsspellbooks.data.CameraShakeManager;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.PlayerRecasts;
import io.redspace.skillcasting.recast.RecastInstance;
import io.redspace.skillcasting.recast.RecastResult;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import net.acetheeldritchking.aces_spell_utils.utils.ChromaticAberrationHandler;
import net.acetheeldritchking.aces_spell_utils.utils.ImpactFrameHandler;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.entities.spells.HollowCrystal.HollowCrystal;
import net.fireofpower.firesenderexpansion.network.SyncFinalCastPacket;
import net.fireofpower.firesenderexpansion.registries.EffectRegistry;
import net.fireofpower.firesenderexpansion.registries.ItemRegistry;
import net.fireofpower.firesenderexpansion.registries.SpellRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;


public class HollowCrystalSpell extends AbstractSpell {
    private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID, "hollow_crystal");
    private final int ticksOfEffect = 400;

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(
                Component.translatable("ui.firesenderexpansion.hollow_crystal_damage", Utils.stringTruncation(getRecastCount(spellLevel,caster) * 15 * getSpellPower(spellLevel,caster)/50,1)),
                Component.translatable("ui.firesenderexpansion.charge_count", getRecastCount(spellLevel,caster))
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
        this.castTime = 40;
        this.baseManaCost = 55;
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
        if (!playerMagicData.getPlayerRecasts().hasRecastForSpell(getSpellId())) {
            playerMagicData.getPlayerRecasts().addRecast(new RecastInstance(getSpellId(), spellLevel, getRecastCount(spellLevel, entity), ticksOfEffect, castSource, null), playerMagicData);
        }
        if(entity.hasEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT)){
            if(!(entity.isCrouching() && entity instanceof ServerPlayer serverPlayer  && net.fireofpower.firesenderexpansion.util.Utils.hasCurio(serverPlayer, ItemRegistry.CRYSTAL_HEART.get()))) {
                entity.addEffect(new MobEffectInstance(EffectRegistry.HOLLOW_CRYSTAL_EFFECT, ticksOfEffect, entity.getEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT).getAmplifier() + 1, false, false, true));
            }else{
                handleFiring(serverPlayer, spellLevel);
            }
        }else{
            if(spellLevel > 1) {
                entity.addEffect(new MobEffectInstance(EffectRegistry.HOLLOW_CRYSTAL_EFFECT, ticksOfEffect, 1, false, false, true));
            }else{
                if(entity instanceof ServerPlayer serverPlayer){
                    entity.addEffect(new MobEffectInstance(EffectRegistry.HOLLOW_CRYSTAL_EFFECT, ticksOfEffect, 1, false, false, true));
                    handleFiring(serverPlayer,spellLevel);
                }
            }
        }

        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
    }

    @Override
    public int getRecastCount(int spellLevel, @Nullable LivingEntity entity) {
        return spellLevel;
    }

    @Override
    public void onRecastFinished(ServerPlayer serverPlayer, RecastInstance recastInstance, RecastResult recastResult, ICastDataSerializable castDataSerializable) {
        super.onRecastFinished(serverPlayer, recastInstance, recastResult, castDataSerializable);
        if(recastResult.isSuccess() && !serverPlayer.level().isClientSide()) {
            handleFiring(serverPlayer, recastInstance.getSpellLevel());
        }
    }

    private void handleFiring(ServerPlayer serverPlayer, int spellLevel){
        PlayerRecasts recasts = MagicData.get(serverPlayer).getPlayerRecasts();
        if(recasts.hasRecastForSpell(SpellRegistries.HOLLOW_CRYSTAL.get().getSpellId())){
            recasts.removeRecast(recasts.getRecastInstance(getSpellId()),RecastResult.USED_ALL_RECASTS);
            recasts.syncAllToPlayer();
        }
        if (serverPlayer.hasEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT)) {
            //animation
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(serverPlayer, new SyncFinalCastPacket(serverPlayer.getUUID(), SpellRegistries.HOLLOW_CRYSTAL.toString(), false));

            //actual casting it
            serverPlayer.addEffect(new MobEffectInstance(EffectRegistry.LOCKED_CAMERA_EFFECT,20,serverPlayer.getEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT).getAmplifier(),true, false));
            HollowCrystal hollowCrystal = new HollowCrystal(serverPlayer.level(), serverPlayer);
            hollowCrystal.setPos(serverPlayer.position().add(0, serverPlayer.getEyeHeight() - hollowCrystal.getBbHeight() /2, 0).add(serverPlayer.getForward().multiply(2.5, 2.5, 2.5)));
            hollowCrystal.setDamage(getDamage(serverPlayer, spellLevel));
            hollowCrystal.setDeltaMovement(0,0,0);
            hollowCrystal.setDelay(20);

            List<ServerPlayer> serverPlayers = serverPlayer.level().getEntitiesOfClass(ServerPlayer.class, hollowCrystal.getBoundingBox().inflate(5.5F * 2));
            for (ServerPlayer player : serverPlayers)
            {
                ChromaticAberrationHandler.trigger(player,0.75f,20);
                CameraShakeManager.addCameraShake(new CameraShakeData(hollowCrystal.level(), 20 + (int) 8.5F, hollowCrystal.position(), 8.5F * 2));
            }

            serverPlayer.removeEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT);
            serverPlayer.level().addFreshEntity(hollowCrystal);
        }
    }

    @Override
    public void onClientPreCast(Level level, int spellLevel, LivingEntity entity, InteractionHand hand, @Nullable MagicData playerMagicData) {
        super.onClientPreCast(level, spellLevel, entity, hand, playerMagicData);
        // attempt to align body with arms so the sword animation plays more smoothly
        entity.setYBodyRot(entity.getYRot());
    }

    public float getDamage(LivingEntity entity, int spellLevel){
        float damagePerCharge = (float) 15;
        if(entity.getEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT) != null) {
            return entity.getEffect(EffectRegistry.HOLLOW_CRYSTAL_EFFECT).getAmplifier() * damagePerCharge * getSpellPower(spellLevel,entity)/50;
        }else{
            return damagePerCharge * getSpellPower(spellLevel,entity)/50;
        }
    }

    @Override
    public AnimationHolder getCastStartAnimation() {
        return FEESpellAnimations.ANIMATION_HOLLOW_CRYSTAL_CHARGE;
    }

    @Override
    public Optional<SoundEvent> getCastFinishSound() {
        return Optional.of(SoundEvents.END_PORTAL_FRAME_FILL);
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
        return CastType.LONG;
    }

    @Override
    public int getCastTime(int spellLevel) {
        return 30;
    }
}
