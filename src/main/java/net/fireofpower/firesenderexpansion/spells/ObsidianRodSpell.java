package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.*; import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.skillcasting.skill.PlayableSound;
import net.fireofpower.firesenderexpansion.entities.spells.ObsidianRod.ObsidianRod;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Optional;

public class ObsidianRodSpell extends AbstractSpell {
    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context) {
        return List.of(
                Component.translatable("ui.irons_spellbooks.effect_length", Utils.timeFromTicks(context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0), 1))
        );
    }

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(5)
            .setCooldownSeconds(60)
            .build();

    public ObsidianRodSpell()
    {
        this.manaCostPerLevel = 1;
        this.baseSpellPower = 30;
        this.spellPowerPerLevel = 8;
        this.castTime = 60;
        this.baseManaCost = 5;
    }

    @Override
    public int provideCastTimeTicks(CastContext context) {
        return this.castTime + 5 * context.getSkillLevel();
    }

    @Override
    public void onCast(ServerLevel level, CastContext context) {}

    @Override
    public void onServerCastTick(CastContext context) {
        if ((context.getSkillcastingData().getActiveCast().remainingTicks(context.level().getGameTime()) - 1) % 5 == 0) {
            ObsidianRod rod = new ObsidianRod(context.level(), context.getOrDefault(SkillcastingComponentTypes.EFFECT_DURATION_TICKS,0));
            rod.setPos(context.position());
            rod.setDamage(context.getOrDefault(SkillcastingComponentTypes.DAMAGE,0f));
            context.level().playSound((Player)null, context.position().x, context.position().y, context.position().z, SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 2.0F, 1.0F);
            rod.shootFromContext(rod, context);
            context.level().addFreshEntity(rod);
        }
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        // Replaces getDamage
        castContext.set(SkillcastingComponentTypes.DAMAGE, 1f);
        // Replaces getRadius
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, (int) (this.getSpellPower(castContext) * 2));
    }

    @Override
    public DefaultConfig getDefaultConfig() {
        return defaultConfig;
    }

    @Override
    public CastType getCastType() {
        return CastType.CONTINUOUS;
    }

    @Override
    public Optional<PlayableSound> provideCastStartSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundEvents.ZOMBIE_VILLAGER_CURE));
    }
}
