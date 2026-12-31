package net.fireofpower.firesenderexpansion.entities.spells.GateOfEnder;

import io.redspace.ironsspellbooks.entity.spells.AbstractMagicProjectile;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.fireofpower.firesenderexpansion.entities.spells.ChainGrapple.EnderChainHookEntity;
import net.fireofpower.firesenderexpansion.entities.spells.ChainGrapple.EnderGrappleChain;
import net.fireofpower.firesenderexpansion.entities.spells.HollowCrystal.HollowCrystal;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.UnstableWeaponEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.claymore.UnstableSummonedClaymoreEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.rapier.UnstableSummonedRapierEntity;
import net.fireofpower.firesenderexpansion.entities.spells.UnstableSwords.sword.UnstableSummonedSwordEntity;
import net.fireofpower.firesenderexpansion.registries.EntityRegistry;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;

public class GatePortal extends AbstractMagicProjectile implements GeoEntity {
    public float speed = 0;
    public int delay = 5;
    private Entity gateItem;
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(GatePortal.class, EntityDataSerializers.INT);

    public GatePortal(Level level, LivingEntity shooter, int delay) {
        this((EntityType) EntityRegistry.GATE_PORTAL.get(), level);
        this.setOwner(shooter);
        this.setNoGravity(true);
        this.delay = delay;
    }

    public GatePortal(EntityType<GatePortal> gatePortalEntityType, Level level) {
        super(gatePortalEntityType,level);
    }

    @Override
    protected void rotateWithMotion() {
    }

    public void shootGateItem(){
        Entity gateItem = getGateItem();
        if(gateItem == null) { return; }
        if(gateItem instanceof EnderGrappleChain chain){
            level().addFreshEntity(chain);
        }
        if(gateItem instanceof UnstableWeaponEntity weapon) {
            gateItem.setXRot(getXRot());
            gateItem.setYRot(getYRot());
            weapon.setSpeed(0.01f);
            weapon.shoot(getLookAngle());
            level().addFreshEntity(gateItem);
        }
        //particles
        if(this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleRegistry.UNSTABLE_ENDER_PARTICLE.get(), this.getX(), this.getY(), this.getZ(), 5, 0, 0, 0, 0.1);
        }
    }

    @Override
    public void travel() {
    }

    @Override
    public void tick() {
        if(tickCount == delay){
            shootGateItem();
        }
        if(tickCount == getLifetime() - 10 && getGateItem() instanceof EnderGrappleChain chain){
            chain.trueBreakChain();
        }
        if(tickCount > getLifetime()){
            discard();
        }
        super.tick();
    }

    public int getLifetime() {
        return this.entityData.get(DURATION);
    }

    public void setLifetime(int lifetime) {
        this.entityData.set(DURATION,lifetime);
    }

    public void setGateItem(Entity gateItem) {
        this.gateItem = gateItem;
    }

    public Entity getGateItem() {
        return gateItem;
    }

    @Override
    public void trailParticles() {

    }

    @Override
    public void impactParticles(double v, double v1, double v2) {

    }

    @Override
    public float getSpeed() {
        return speed;
    }

    @Override
    public Optional<Holder<SoundEvent>> getImpactSound() {
        return Optional.empty();
    }

    private final AnimationController<GatePortal> animationController = new AnimationController<>(this, "controller", 0, this::predicate);
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(animationController);
    }

    private PlayState predicate(AnimationState<GatePortal> event){
        if(tickCount <= 10) {
            event.getController().setAnimation(RawAnimation.begin().thenPlayAndHold("misc.open"));
        }else if(tickCount >= getLifetime() - 10){
            event.getController().setAnimation(RawAnimation.begin().thenPlayAndHold("misc.close"));
        }
        return PlayState.CONTINUE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DURATION,0);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
