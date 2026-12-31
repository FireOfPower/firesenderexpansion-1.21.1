//package net.fireofpower.firesenderexpansion.spells;
//
//import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
//import io.redspace.ironsspellbooks.data.MagicData;
//import io.redspace.ironsspellbooks.registries.SchoolRegistry;
//import io.redspace.ironsspellbooks.spells.*; import io.redspace.skillcasting.cast.*; import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
//import io.redspace.skillcasting.animation.AnimationHolder;
//import io.redspace.ironsspellbooks.util.Utils;
//import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
//import io.redspace.ironsspellbooks.damage.DamageSources;
//import io.redspace.ironsspellbooks.entity.spells.EarthquakeAoe;
//import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
//import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
//import io.redspace.ironsspellbooks.util.ParticleHelper;
//import net.fireofpower.firesenderexpansion.FiresEnderExpansion;
//import net.fireofpower.firesenderexpansion.entities.spells.GateOfEnder.GatePortal;
//import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.javelin.UnstableSummonedJavelinEntity;
//import net.minecraft.network.chat.Component;
//import net.minecraft.network.chat.MutableComponent;
//import net.minecraft.resources.ResourceLocation;
//import net.minecraft.server.level.ServerLevel;
//import net.minecraft.server.level.ServerPlayer;
//import net.minecraft.sounds.SoundEvent;
//import net.minecraft.sounds.SoundEvents;
//import net.minecraft.world.effect.MobEffectInstance;
//import net.minecraft.world.entity.Entity;
//import net.minecraft.world.entity.LivingEntity;
//import net.minecraft.world.item.enchantment.EnchantmentHelper;
//import net.minecraft.world.level.ClipContext;
//import net.minecraft.world.level.Level;
//import net.minecraft.world.phys.AABB;
//import net.minecraft.world.phys.Vec3;
//import net.minecraft.world.phys.shapes.CollisionContext;
//import org.jetbrains.annotations.Nullable;
//
//import java.util.List;
//import java.util.Optional;
//
//public class GateJavelinSpell extends AbstractSpell {
//    private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath(FiresEnderExpansion.MODID, "dragons_fury");
//
//    private final DefaultConfig defaultConfig = new DefaultConfig()
//            .setMaxLevel(1)
//            .setCooldownSeconds(8)
//            .setMinRarity(SpellRarity.LEGENDARY)
//            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
//            .build();
//
//    @Override
//    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
//        return List.of(
//                Component.translatable("ui.irons_spellbooks.damage", Utils.stringTruncation(getSpellPower(spellLevel, caster), 1))
//        );
//    }
//
//    public GateJavelinSpell(){
//        this.manaCostPerLevel = 5;
//        this.baseSpellPower = 10;
//        this.spellPowerPerLevel = 2;
//        this.castTime = 30;
//        this.baseManaCost = 40;
//    }
//
//    @Override
//    public AnimationHolder getCastStartAnimation() {
//        return SpellAnimations.OVERHEAD_MELEE_SWING_ANIMATION;
//    }
//
//    @Override
//    public AnimationHolder getCastFinishAnimation() {
//        return AnimationHolder.pass();
//    }
//
//    @Override
//    public ResourceLocation getSpellResource() {
//        return spellId;
//    }
//
//    @Override
//    public DefaultConfig getDefaultConfig() {
//        return defaultConfig;
//    }
//
//    @Override
//    public CastType getCastType() {
//        return CastType.LONG;
//    }
//
//    @Override
//    public void onServerPreCast(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
//        //summon a portal, from which a javelin emerges
//        GatePortal gate = new GatePortal(level,entity,10);
//        gate.setPos(entity.position().add(0,2,0));
//
//        UnstableSummonedJavelinEntity javelin = new UnstableSummonedJavelinEntity(level,entity);
//
//        gate.setXRot(entity.getXRot());
//        gate.setYRot(entity.getYRot());
//        super.onServerPreCast(level, spellLevel, entity, playerMagicData);
//    }
//
//    public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
//        super.onCast(level, spellLevel, entity, castSource, playerMagicData);
//    }
//
//    private float getDamage(int spellLevel, LivingEntity entity) {
//        return getSpellPower(spellLevel, entity);
//    }
//
//    @Override
//    public Optional<SoundEvent> getCastFinishSound() {
//        return Optional.of(SoundEvents.ENDER_DRAGON_AMBIENT);
//    }
//}
