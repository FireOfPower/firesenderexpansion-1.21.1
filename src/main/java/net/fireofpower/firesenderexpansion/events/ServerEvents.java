package net.fireofpower.firesenderexpansion.events;

import io.redspace.ironsspellbooks.events.config.ModifyDefaultConfigValuesEvent;
import io.redspace.ironsspellbooks.config.spell_config.SpellConfigParameter;
import io.redspace.ironsspellbooks.events.CustomizeScrollModNameEvent;
import io.redspace.ironsspellbooks.events.SpellTeleportEvent;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.spells.eldritch.TelekinesisSpell;
import io.redspace.skillcasting.event.SkillCastEvent;
import net.fireofpower.firesenderexpansion.capabilities.magic.VoidDimensionManager;
import net.fireofpower.firesenderexpansion.registries.EffectRegistry;
import net.fireofpower.firesenderexpansion.registries.SpellRegistries;
import net.fireofpower.firesenderexpansion.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

import static io.redspace.ironsspellbooks.spells.ender.TeleportSpell.particleCloud;
import static net.fireofpower.firesenderexpansion.FiresEnderExpansion.MODID;

@EventBusSubscriber
public class ServerEvents {

    @SubscribeEvent
    public static void useCoreOfEnder(SkillCastEvent.PostCast event){
        if(event.getSkill().value() instanceof AbstractSpell && event.getCastContext().entityOwner() instanceof Player player && !player.hasEffect(EffectRegistry.ANCHORED_EFFECT) && Utils.hasCurio(player, net.fireofpower.firesenderexpansion.registries.ItemRegistry.CORE_OF_ENDER.get())){
            double d0 = player.getX();
            double d1 = player.getY();
            double d2 = player.getZ();
            double maxRadius = 12.0;
            Level level = player.level();
            RandomSource random = player.getRandom();

            for(int i = 0; i < 16; ++i) {
                double minRadius = maxRadius / 2.0;
                Vec3 vec = new Vec3((double)random.nextInt((int)minRadius, (int)maxRadius), (double)0.0F, (double)0.0F);
                int degrees = random.nextInt(360);
                vec = vec.yRot((float)degrees * ((float)Math.PI / 180F));
                double x = d0 + vec.x;
                double y = Mth.clamp(player.getY() + ((double)player.getRandom().nextInt((int)maxRadius) - maxRadius / (double)2.0F), (double)level.getMinBuildHeight(), (double)(level.getMinBuildHeight() + ((ServerLevel)level).getLogicalHeight() - 1));
                double z = d2 + vec.z;
                if (player.isPassenger()) {
                    player.stopRiding();
                }

                if (player.randomTeleport(x, y, z, true)) {
                    level.playSound((Player)null, d0, d1, d2, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
                    player.playSound(SoundEvents.ENDERMAN_TELEPORT, 2.0F, 1.0F);
                    break;
                }

                particleCloud(player.level(),player.position());

                if (maxRadius > (double)2.0F) {
                    --maxRadius;
                }
            }
        }
    }

    @SubscribeEvent
    public static void preventAnchoredTeleportation(EntityTeleportEvent event) {
        if (event.getEntity().level() instanceof ServerLevel && event.getEntity() instanceof LivingEntity living && living.hasEffect(EffectRegistry.ANCHORED_EFFECT) && !(event instanceof EntityTeleportEvent.TeleportCommand)) {
            event.setCanceled(true);
            if(event.getEntity() instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("msg.firesenderexpansion.cannot_teleport")
                        .withStyle(s -> s.withColor(TextColor.fromRgb(0xF35F5F)))));
                serverPlayer.level().playSound(null, serverPlayer.getX(), serverPlayer.getY(), serverPlayer.getZ(),
                        SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, 1f);
            }
        }
    }

    @SubscribeEvent
    public static void preventVoidDimensionSpells(SkillCastEvent.PreCast event){
        if((event.getSkill().value().equals(SpellRegistry.ROOT_SPELL.get()) ||
                event.getSkill().value().equals(SpellRegistry.RECALL_SPELL.get()) ||
                event.getSkill().value().equals(SpellRegistries.INFINITE_VOID.get()))
                && event.getCastContext().level().dimension().equals(VoidDimensionManager.VOID_DIMENSION)){
            event.setCanceled(true);
            if(event.getCastContext().entityOwner() instanceof ServerPlayer serverPlayer){
                serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("msg.firesenderexpansion.cannot_cast")
                        .withStyle(s -> s.withColor(TextColor.fromRgb(0xF35F5F)))));
            }
        }
    }

    @SubscribeEvent
    public static void onLivingExperienceDropEvent(LivingExperienceDropEvent event){
        int items = event.getDroppedExperience();
        if(event.getEntity().hasEffect(EffectRegistry.INFINITE_VOID_EFFECT)){
            if(items != 0 && event.getAttackingPlayer() != null){
                event.getAttackingPlayer().giveExperiencePoints(items);
                event.setDroppedExperience(0);
            }
        }
    }

    @SubscribeEvent
    public static void onTeleportSpellCast(SpellTeleportEvent event){
        if(event.getEntity() instanceof LivingEntity entity) {
            boolean hasAnchoredEffect = entity.hasEffect(EffectRegistry.ANCHORED_EFFECT);
            if (entity instanceof ServerPlayer player && !player.level().isClientSide()) {
                if (hasAnchoredEffect) {
                    event.setCanceled(true);

                    if (player instanceof ServerPlayer serverPlayer) {
                        // display a message to the player
                        serverPlayer.connection.send(new ClientboundSetActionBarTextPacket(Component.translatable("msg.firesenderexpansion.cannot_teleport")
                                .withStyle(s -> s.withColor(TextColor.fromRgb(0xF35F5F)))));
                        serverPlayer.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                                SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.5f, 1f);
                    }
                }
            }
        }
    }

    @EventBusSubscriber(modid = MODID/*, bus = EventBusSubscriber.Bus.GAME*/)
    public static class StartupEvents{

        @SubscribeEvent
        public static void modifyTelekinesisSchool(ModifyDefaultConfigValuesEvent event){
            if(event.getSpell() instanceof TelekinesisSpell){
                event.setDefaultValue(SpellConfigParameter.SCHOOL, SchoolRegistry.ENDER.get());
            }
        }

        @SubscribeEvent
        public static void modifyModNameDisplay(CustomizeScrollModNameEvent event){
            if(event.getModId().equals(MODID)){
                String text = event.getModName().getString();
                String[] split = text.split(" ");
                MutableComponent result = Component.empty();
                for(int i = 0; i < split.length; i++){
                    if(i == 0) {
                        result.append(Component.literal(split[i]).withStyle(ChatFormatting.DARK_PURPLE));
                        result.append(" ");
                    }else if(i == 1){
                        result.append(Component.literal(split[i]).withStyle(ChatFormatting.LIGHT_PURPLE));
                        result.append(" ");
                    }else {
                        result.append(Component.literal(split[i]).withStyle(ChatFormatting.DARK_PURPLE));
                    }
                }
                event.setModName(result);
            }
        }
    }
}
