package net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords;

import io.redspace.ironsspellbooks.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.skillcasting.skill.PlayableSound;
import net.fireofpower.firesenderexpansion.registries.EntityRegistry;
import net.fireofpower.firesenderexpansion.registries.SpellRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;

public abstract class UnstableWeaponEntity extends AbstractMagicProjectile implements GeoEntity {

    private float speed = 2f;
    private Vec3 location;

    public UnstableWeaponEntity(Level level, LivingEntity shooter) {
        this((EntityType) EntityRegistry.UNSTABLE_SUMMONED_SWORD.get(), level);
        this.setOwner(shooter);
        this.setNoGravity(true);
    }

    public UnstableWeaponEntity(EntityType<? extends UnstableWeaponEntity> UnstableWeaponEntityEntityType, Level level) {
        super(UnstableWeaponEntityEntityType,level);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        return;
    }

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private final AnimationController<UnstableWeaponEntity> meleeController = new AnimationController<>(this, "animations", 0, this::predicate);
    RawAnimation animationToPlay = null;

    @Override
    public double getBoneResetTime() {
        return 3;
    }

    private PlayState predicate(AnimationState<UnstableWeaponEntity> animationEvent) {
        var controller = animationEvent.getController();

        if (this.animationToPlay != null) {
            controller.forceAnimationReset();
            controller.setAnimation(animationToPlay);
            animationToPlay = null;
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(meleeController);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public Optional<PlayableSound> getImpactSound() {
        return Optional.empty();
    }

    @Override
    public void tick() {
        if(tickCount > 10){
            if(speed < 2) {
                speed = 2;
            }
            if(getDeltaMovement().length() != speed){
                setDeltaMovement(getDeltaMovement().normalize().scale(2));
            }
            var entities = level().getEntities(this, this.getBoundingBox());
            for (Entity entity : entities) {
                if(canHitEntity(entity)) {
                    DamageSources.applyDamage(entity, damage, SpellRegistries.GATE_OF_ENDER.get().getDamageSource(level(),this, getOwner()));
                }
            }
        }
        if(tickCount > 100){
            this.discard();
        }
        super.tick();
    }

    public void setSpeed(float speed) {
        this.speed = speed;
    }

    public float getSpeed() {
        return speed;
    }
}