package com.gojo500m.entity;

import com.gojo500m.combat.GojoDamage;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.EnumSet;

public class Gojo500MEntity extends Monster {
    private int rainbowCooldown;
    private int blackFlashCooldown;
    private int rainbowShotsRemaining;
    private int blackFlashHitsRemaining;
    private int rainbowNextShot = -1;
    private int blackFlashNextHit = -1;
    private int barrierEffectCooldown;

    public Gojo500MEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setHealth(this.getMaxHealth());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10000.0D)
                .add(Attributes.ATTACK_DAMAGE, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 2.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new BlackFlashStanceGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, LivingEntity.class, 32.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, false, false, this::wantsToAttack));
    }

    private boolean wantsToAttack(LivingEntity other) {
        if (!other.isAlive() || other == this || other instanceof Gojo500MEntity || other.isSpectator()) {
            return false;
        }
        if (other instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(other.getType());
        boolean otherMod = key != null && !"minecraft".equals(key.getNamespace()) && !"gojo500m".equals(key.getNamespace());
        boolean hostile = other instanceof Enemy;
        boolean marked = other instanceof Mob mob && mob.getTarget() != null;
        return hostile || otherMod || marked;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, net.minecraft.world.DifficultyInstance difficulty, MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag tag) {
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, reason, spawnData, tag);
        this.setPersistenceRequired();
        this.setHealth(this.getMaxHealth());
        return data;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.OUT_OF_WORLD)) {
            return super.hurt(source, amount);
        }
        this.aggroFrom(source.getEntity());
        this.showBarrier();
        return false;
    }

    @Override
    protected void actuallyHurt(DamageSource source, float amount) {
        if (source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.OUT_OF_WORLD)) {
            super.actuallyHurt(source, amount);
            return;
        }
        this.showBarrier();
    }

    private void aggroFrom(@Nullable Entity attacker) {
        if (!(attacker instanceof LivingEntity living) || living == this || living instanceof Gojo500MEntity) {
            return;
        }
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return;
        }
        this.setLastHurtByMob(living);
        this.setTarget(living);
    }

    public void showBarrier() {
        if (this.barrierEffectCooldown > 0 || !(this.level() instanceof ServerLevel server)) {
            return;
        }
        this.barrierEffectCooldown = 4;
        double x = this.getX();
        double y = this.getY() + this.getBbHeight() * 0.65D;
        double z = this.getZ();
        server.sendParticles(ParticleTypes.END_ROD, x, y, z, 40, 0.75D, 0.9D, 0.75D, 0.12D);
        server.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 28, 0.6D, 0.8D, 0.6D, 0.02D);
        server.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.1F, 1.5F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) {
            this.setRemainingFireTicks(0);
            if (this.barrierEffectCooldown > 0) {
                this.barrierEffectCooldown--;
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickAbilities();
    }

    private void tickAbilities() {
        LivingEntity target = this.getTarget();
        if (this.rainbowShotsRemaining > 0) {
            this.tickRainbow(target);
            return;
        }
        if (this.blackFlashHitsRemaining > 0) {
            this.tickBlackFlash(target);
            return;
        }
        if (this.rainbowCooldown > 0) {
            this.rainbowCooldown--;
        }
        if (this.blackFlashCooldown > 0) {
            this.blackFlashCooldown--;
        }
        if (target == null || !target.isAlive()) {
            return;
        }
        double distance = this.distanceTo(target);
        if (distance < 4.0D && this.blackFlashCooldown <= 0) {
            this.blackFlashHitsRemaining = 4;
            this.blackFlashNextHit = this.tickCount;
            this.tickBlackFlash(target);
        } else if (distance >= 4.0D && this.rainbowCooldown <= 0) {
            this.rainbowShotsRemaining = 10;
            this.rainbowNextShot = this.tickCount;
            this.tickRainbow(target);
        }
    }

    private void tickRainbow(LivingEntity target) {
        if (target == null || !target.isAlive()) {
            this.rainbowShotsRemaining = 0;
            this.rainbowCooldown = 100;
            return;
        }
        this.getLookControl().setLookAt(target, 40.0F, 40.0F);
        if (this.tickCount < this.rainbowNextShot) {
            return;
        }
        HollowRainbowEntity.shoot(this, target);
        this.rainbowShotsRemaining--;
        this.rainbowNextShot = this.tickCount + 4;
        if (this.rainbowShotsRemaining <= 0) {
            this.rainbowCooldown = 100;
        }
    }

    private void tickBlackFlash(LivingEntity target) {
        if (target == null || !target.isAlive()) {
            this.blackFlashHitsRemaining = 0;
            this.blackFlashCooldown = 60;
            return;
        }
        this.getLookControl().setLookAt(target, 40.0F, 40.0F);
        if (this.distanceTo(target) > 2.4D) {
            this.getNavigation().moveTo(target, 1.4D);
        }
        if (this.tickCount < this.blackFlashNextHit) {
            return;
        }
        if (this.distanceTo(target) <= 6.0D) {
            this.swing(InteractionHand.MAIN_HAND);
            GojoDamage.pierce(target, GojoDamage.blackFlash(this.level(), this), 500.0F);
            if (target.isAlive()) {
                target.knockback(3.4D, this.getX() - target.getX(), this.getZ() - target.getZ());
                target.setDeltaMovement(target.getDeltaMovement().add(0.0D, 0.42D, 0.0D));
                target.hurtMarked = true;
            }
            this.burstBlackFlash(target);
        }
        this.blackFlashHitsRemaining--;
        this.blackFlashNextHit = this.tickCount + 3;
        if (this.blackFlashHitsRemaining <= 0) {
            this.blackFlashCooldown = 60;
        }
    }

    private void burstBlackFlash(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.55D;
        double z = target.getZ();
        server.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 22, 0.35D, 0.45D, 0.35D, 0.02D);
        server.sendParticles(new DustParticleOptions(new Vector3f(0.9F, 0.02F, 0.02F), 1.55F), x, y, z, 30, 0.45D, 0.5D, 0.45D, 0.0D);
        float pitch = 0.75F + this.random.nextFloat() * 0.35F;
        server.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.HOSTILE, 0.9F, pitch);
        server.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.0F, 0.55F);
    }

    int blackFlashHitsRemaining() {
        return this.blackFlashHitsRemaining;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RainbowCooldown", this.rainbowCooldown);
        tag.putInt("BlackFlashCooldown", this.blackFlashCooldown);
        tag.putInt("RainbowShots", this.rainbowShotsRemaining);
        tag.putInt("BlackFlashHits", this.blackFlashHitsRemaining);
        tag.putInt("RainbowNextShot", this.rainbowNextShot);
        tag.putInt("BlackFlashNextHit", this.blackFlashNextHit);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.rainbowCooldown = tag.getInt("RainbowCooldown");
        this.blackFlashCooldown = tag.getInt("BlackFlashCooldown");
        this.rainbowShotsRemaining = tag.getInt("RainbowShots");
        this.blackFlashHitsRemaining = tag.getInt("BlackFlashHits");
        this.rainbowNextShot = tag.getInt("RainbowNextShot");
        this.blackFlashNextHit = tag.getInt("BlackFlashNextHit");
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    private static final class BlackFlashStanceGoal extends Goal {
        private final Gojo500MEntity gojo;

        private BlackFlashStanceGoal(Gojo500MEntity gojo) {
            this.gojo = gojo;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return this.gojo.blackFlashHitsRemaining() > 0 && this.gojo.getTarget() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return this.canUse();
        }

        @Override
        public void tick() {
            LivingEntity target = this.gojo.getTarget();
            if (target == null) {
                return;
            }
            this.gojo.getLookControl().setLookAt(target, 40.0F, 40.0F);
            if (this.gojo.distanceTo(target) > 2.2D) {
                this.gojo.getNavigation().moveTo(target, 1.5D);
            } else {
                this.gojo.getNavigation().stop();
            }
        }
    }
}
