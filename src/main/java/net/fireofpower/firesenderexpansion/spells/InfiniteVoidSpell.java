package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.data.MagicData;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*; import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.skillcasting.animation.AnimationHolder;
import io.redspace.ironsspellbooks.data.CameraShakeData;
import io.redspace.ironsspellbooks.data.CameraShakeManager;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
import net.fireofpower.firesenderexpansion.entities.spells.InfiniteVoid.InfiniteVoid;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public class InfiniteVoidSpell extends AbstractSpell {

    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.effect_length", Utils.timeFromTicks(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,-1), 1)),
                Component.translatable("ui.aces_spell_utils.refinement", Utils.stringTruncation(getRefinement(context), 0))
        );
    }

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.LEGENDARY)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(1)
            .setCooldownSeconds(600)
            .build();

    public InfiniteVoidSpell()
    {
        this.manaCostPerLevel = 0;
        this.baseSpellPower = 30;
        this.spellPowerPerLevel = 8;
        this.castTime = 60;
        this.baseManaCost = 500;
    }
    
    @Override
    public void onCast(ServerLevel level, CastContext context) {
        if(!(context.entityOwner() instanceof LivingEntity)){
            return;
        }
        int refinement = (int)(getRefinement(context));
        InfiniteVoid infiniteVoid = new InfiniteVoid(level, context.entityOwner(), context.getOrDefault(SkillcastingComponentTypes.CAST_RADIUS,10f).intValue(), refinement, context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,30));
        infiniteVoid.moveTo(context.position());
        level.addFreshEntity(infiniteVoid);
        CameraShakeManager.addCameraShake(new CameraShakeData(level,40, context.position(), 20));
        ((LivingEntity) context.entityOwner()).addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 10, false, false, false));
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.CAST_RADIUS, 10f);
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, 30);
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.LONG;
    }

    public float getRefinement(CastContext context){
        return getSpellPower(context);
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
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundEvents.BEACON_ACTIVATE));
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundRegistry.BLACK_HOLE_CAST));
    }

    @Override
    public AnimationHolder provideCastStartAnimation(CastContext castContext) {
        return FEESpellAnimations.ANIMATION_INFINITE_VOID_CAST;
    }
}
