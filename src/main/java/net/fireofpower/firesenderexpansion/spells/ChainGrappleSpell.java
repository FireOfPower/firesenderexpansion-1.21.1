package net.fireofpower.firesenderexpansion.spells;

import io.redspace.ironsspellbooks.config.spell_config.DefaultConfig;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.spells.*; import io.redspace.skillcasting.cast.*;
import io.redspace.skillcasting.recast.RecastConfig;
import io.redspace.skillcasting.registry.SkillcastingComponentTypes;
import io.redspace.skillcasting.skill.*; import io.redspace.skillcasting.container.*;
import io.redspace.ironsspellbooks.util.Utils;
import net.fireofpower.firesenderexpansion.entities.spells.ChainGrapple.EnderChainHookEntity;
import net.fireofpower.firesenderexpansion.entities.spells.ChainGrapple.EnderGrappleChain;
import net.fireofpower.firesenderexpansion.registries.ItemRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Optional;

public class ChainGrappleSpell extends AbstractSpell {

    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.EPIC)
            .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
            .setMaxLevel(1)
            .setCooldownSeconds(10)
            .build();


    @Override
    public List<MutableComponent> getUniqueInfo(CastContext context){
        return List.of(
                Component.translatable("ui.irons_spellbooks.distance", Utils.stringTruncation(context.getOrDefault(SkillcastingComponentTypes.CAST_RANGE,0f), 1))
        );
    }

    public ChainGrappleSpell(){
        this.manaCostPerLevel = 15;
        this.baseSpellPower = 5;
        this.spellPowerPerLevel = 3;
        this.castTime = 0;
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
    public Optional<RecastConfig> provideRecastConfig(CastContext castContext) {
        if(castContext.entityOwner() instanceof Player player && net.fireofpower.firesenderexpansion.util.Utils.hasCurio(player, ItemRegistry.ANCIENT_CHAIN.get())){
            return Optional.of(new RecastConfig(3, 80));
        }
        return Optional.empty();
    }

    public void onCast(ServerLevel world, CastContext context) {
        if(context.entityOwner() == null){
            return;
        }
        EnderChainHookEntity projectile = new EnderChainHookEntity(world, context.entityOwner());
        projectile.setPos(context.position());
        projectile.setDamage(10);
        int multiplier = 1;
        if(context.entityOwner() instanceof Player player && net.fireofpower.firesenderexpansion.util.Utils.hasCurio(player, ItemRegistry.ANCIENT_CHAIN.get())){
            multiplier = 2;
        }
        projectile.shoot(context.direction(),multiplier);

        EnderGrappleChain chain = new EnderGrappleChain(world, context.entityOwner(), projectile);
        chain.setHealth(10);
        chain.setLifetime(200);
        chain.setMaxLength(context.getOrDefault(SkillcastingComponentTypes.CAST_RANGE,0f));

        projectile.setChain(chain);

        world.addFreshEntity(projectile);
        world.addFreshEntity(chain);
    }

    @Override
    public void buildContextComponents(CastContext castContext) {
        super.buildContextComponents(castContext);
        castContext.set(SkillcastingComponentTypes.CAST_RANGE, getSpellPower(castContext) * 25);
        castContext.set(SkillcastingComponentTypes.EFFECT_DURATION_TICKS, castContext.getSkillLevel() * 5 + (int)(getSpellPower(castContext)) * 3);
    }

    @Override
    public Optional<PlayableSound> provideOnCastSound(CastContext castContext) {
        return Optional.of(PlayableSound.standard(SoundRegistry.CHARGE_CHAINS));
    }
}
