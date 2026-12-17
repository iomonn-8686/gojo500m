package com.gojo500m.entity;

import com.gojo500m.combat.GojoDamage;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public abstract class TechniqueOrbEntity extends ThrowableProjectile {
    private static final EntityDataAccessor<Boolean> IMPACTED =
            SynchedEntityData.defineId(TechniqueOrbEntity.class, EntityDataSerializers.BOOLEAN);

    private final Map<UUID, FrozenMobState> frozenMobs = new HashMap<>();
    private final Map<UUID, Integer> lastEntityHitTicks = new HashMap<>();
    private int fieldTicks;
    private double distanceTravelled;

    protected TechniqueOrbEntity(EntityType<? extends TechniqueOrbEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    protected TechniqueOrbEntity(EntityType<? extends TechniqueOrbEntity> type, Level level, LivingEntity owner) {
        super(type, owner, level);
        this.setNoGravity(true);
        this.setGlowingTag(true);
    }

    public static void shoot(LivingEntity shooter, @Nullable LivingEntity target, Technique technique) {
        Vec3 eye = shooter.getEyePosition();
        Vec3 direction = target == null
                ? shooter.getLookAngle()
                : target.getBoundingBox().getCenter().subtract(eye);
        if (direction.lengthSqr() < 1.0E-4D) {
            direction = shooter.getLookAngle();
        }
        direction = direction.normalize();

        TechniqueOrbEntity orb = switch (technique) {
            case RED -> new RedTechniqueEntity(shooter.level(), shooter);
            case BLUE -> new BlueTechniqueEntity(shooter.level(), shooter);
            case YELLOW -> new YellowTechniqueEntity(shooter.level(), shooter);
            case GREEN -> new GreenTechniqueEntity(shooter.level(), shooter);
            case ORANGE -> new OrangeTechniqueEntity(shooter.level(), shooter);
        };
        Vec3 start = eye.add(direction.scale(1.2D));
        orb.setPos(start.x, start.y, start.z);
        orb.shoot(direction.x, direction.y, direction.z, 2.2F, 0.0F);
        shooter.level().addFreshEntity(orb);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(IMPACTED, false);
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    public abstract Technique getTechnique();

    public boolean isImpacted() {
        return this.entityData.get(IMPACTED);
    }

    @Override
    public void tick() {
        Vec3 previousPosition = this.position();
        super.tick();
        if (this.isRemoved()) {
            return;
        }
        if (!this.level().isClientSide) {
            int radius = this.isPiercingTechnique() ? 4 : 3;
            carveTunnel(radius);
        }
        Vec3 currentPosition = this.position();
        double stepDistance = currentPosition.distanceTo(previousPosition);
        boolean reachedRangeLimit = this.distanceTravelled + stepDistance >= 60.0D;
        if (!this.isImpacted() && this.isPiercingTechnique()
                && (this.tickCount >= 50 || reachedRangeLimit)) {
            double remainingDistance = 60.0D - this.distanceTravelled;
            Vec3 endPoint = reachedRangeLimit && stepDistance > 1.0E-7D
                    ? previousPosition.add(currentPosition.subtract(previousPosition).scale(remainingDistance / stepDistance))
                    : currentPosition;
            if (reachedRangeLimit) {
                this.distanceTravelled = 60.0D;
            }
            this.burst(endPoint, this.getTechnique() == Technique.RED ? 10.0D : 4.0D,
                    this.getTechnique() == Technique.RED ? 2000.0F : 5000.0F,
                    this.getTechnique() == Technique.RED ? 7.0D : 2.5D,
                    this.getTechnique() == Technique.ORANGE);
            return;
        }
        this.distanceTravelled += stepDistance;
        if (this.level().isClientSide) {
            if (this.isImpacted()) {
                this.spawnFieldParticles();
            } else {
                this.spawnOrbParticles();
            }
            return;
        }

        if (!this.isImpacted()) {
            if (!this.isPiercingTechnique() && this.tickCount > 120) {
                this.discard();
            }
            return;
        }

        this.fieldTicks++;
        switch (this.getTechnique()) {
            case BLUE -> this.tickBlueField();
            case YELLOW -> this.tickYellowField();
            case GREEN -> this.tickGreenField();
            default -> {
            }
        }
        if (this.fieldTicks >= 100) {
            this.restoreFrozenMobs();
            this.discard();
        }
    }

    private void carveTunnel(int radius) {
        if (this.isImpacted()) {
            return;
        }
        BlockPos center = this.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-radius, -radius, -radius),
                center.offset(radius, radius, radius))) {
            if (pos.distSqr(center) <= radius * radius
                    && !this.level().isEmptyBlock(pos)
                    && this.level().getBlockState(pos).getBlock() != Blocks.BEDROCK) {
                this.level().removeBlock(pos, false);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide || this.isImpacted()) {
            return;
        }
        if (this.isPiercingTechnique()) {
            this.hitPiercingTarget(result.getEntity());
        } else {
            this.landAsField(result.getLocation());
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (this.level().isClientSide || this.isImpacted()) {
            return;
        }
        if (this.isPiercingTechnique()) {
            if (this.getTechnique() == Technique.RED) {
                this.detonateRed(result.getLocation());
            } else {
                this.detonateOrange(result.getLocation());
            }
        } else {
            this.landAsField(result.getLocation());
        }
    }

    private void landAsField(Vec3 position) {
        this.setPos(position.x, position.y, position.z);
        this.entityData.set(IMPACTED, true);
        this.setDeltaMovement(Vec3.ZERO);
        this.setNoGravity(true);
        if (!this.level().isClientSide) {
            switch (this.getTechnique()) {
                case BLUE -> this.level().explode(this.getOwner(), position.x, position.y, position.z,
                        6.0F, Level.ExplosionInteraction.MOB);
                case YELLOW -> this.level().explode(this.getOwner(), position.x, position.y, position.z,
                        6.0F, Level.ExplosionInteraction.MOB);
                case GREEN -> this.level().explode(this.getOwner(), position.x, position.y, position.z,
                        5.0F, Level.ExplosionInteraction.MOB);
                default -> {
                }
            }
        }
        if (this.level() instanceof ServerLevel server) {
            server.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                    SoundSource.HOSTILE, 1.4F, this.getTechnique().soundPitch);
        }
    }

    private void hitPiercingTarget(Entity target) {
        if (!(target instanceof LivingEntity living) || !this.isEnemy(living)) {
            return;
        }
        Integer lastHit = this.lastEntityHitTicks.get(living.getUUID());
        if (lastHit != null && this.tickCount - lastHit < 5) {
            return;
        }
        this.lastEntityHitTicks.put(living.getUUID(), this.tickCount);

        boolean red = this.getTechnique() == Technique.RED;
        this.damageTarget(living, red ? 2000.0F : 5000.0F);
        Vec3 direction = this.getDeltaMovement().normalize();
        double knockback = red ? 5.0D : 3.0D;
        living.setDeltaMovement(living.getDeltaMovement().add(direction.scale(knockback))
                .add(0.0D, red ? 0.9D : 0.55D, 0.0D));
        living.hurtMarked = true;
        if (!red) {
            living.setSecondsOnFire(10);
        }
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(new DustParticleOptions(this.getTechnique().color, 2.0F),
                    living.getX(), living.getY() + living.getBbHeight() * 0.5D, living.getZ(),
                    18, 0.35D, 0.45D, 0.35D, 0.08D);
        }
    }

    private boolean isPiercingTechnique() {
        return this.getTechnique() == Technique.RED || this.getTechnique() == Technique.ORANGE;
    }

    private void detonateRed(Vec3 center) {
        this.burst(center, 10.0D, 2000.0F, 7.0D, false);
        this.level().explode(this.getOwner(), center.x, center.y, center.z, 10.0F, Level.ExplosionInteraction.MOB);
    }

    private void detonateOrange(Vec3 center) {
        this.burst(center, 4.0D, 5000.0F, 2.5D, true);
        this.level().explode(this.getOwner(), center.x, center.y, center.z, 8.0F, Level.ExplosionInteraction.MOB);
    }

    private void burst(Vec3 center, double radius, float damage, double knockback, boolean ignite) {
        if (!(this.level() instanceof ServerLevel server)) {
            this.discard();
            return;
        }
        server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        server.sendParticles(new DustParticleOptions(this.getTechnique().color, 2.8F),
                center.x, center.y, center.z, 80, 1.4D, 1.4D, 1.4D, 0.12D);
        server.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3.0F, 0.7F);

        for (LivingEntity target : this.enemiesInRadius(center, radius)) {
            GojoDamage.pierce(target, GojoDamage.hollowRainbow(this.level(), this, this.getOwner()), damage);
            Vec3 away = target.position().subtract(center);
            if (away.lengthSqr() < 1.0E-4D) {
                away = new Vec3(0.0D, 1.0D, 0.0D);
            }
            target.setDeltaMovement(target.getDeltaMovement().add(away.normalize().scale(knockback))
                    .add(0.0D, knockback * 0.22D, 0.0D));
            target.hurtMarked = true;
            if (ignite) {
                target.setSecondsOnFire(10);
            }
        }
        this.discard();
    }

    private void tickBlueField() {
        Vec3 center = this.position();
        if (this.fieldTicks % 20 == 0) {
            this.level().explode(this.getOwner(), center.x, center.y, center.z,
                    6.0F, Level.ExplosionInteraction.MOB);
            carveBlocksAround(center, 6);
        }
        for (LivingEntity target : this.enemiesInRadius(center, 12.0D)) {
            Vec3 towardCenter = center.subtract(target.position());
            if (towardCenter.lengthSqr() > 0.01D) {
                target.setDeltaMovement(target.getDeltaMovement().add(towardCenter.normalize().scale(0.22D)));
                target.hurtMarked = true;
            }
            if (this.fieldTicks % 20 == 0) {
                this.damageTarget(target, 1000.0F);
            }
        }

        private void carveBlocksAround(Vec3 center, int radius) {
            BlockPos origin = BlockPos.containing(center);
            for (BlockPos pos : BlockPos.betweenClosed(
                    origin.offset(-radius, -radius, -radius),
                    origin.offset(radius, radius, radius))) {
                if (pos.distSqr(origin) <= radius * radius
                        && !this.level().isEmptyBlock(pos)
                        && this.level().getBlockState(pos).getBlock() != Blocks.BEDROCK) {
                    this.level().removeBlock(pos, false);
                }
            }
        }
    }

    private void tickYellowField() {
        Vec3 center = this.position();
        for (Mob target : this.level().getEntitiesOfClass(Mob.class,
                AABB.ofSize(center, 20.0D, 20.0D, 20.0D),
                mob -> mob.isAlive() && this.isEnemy(mob) && mob.distanceToSqr(center) <= 100.0D)) {
            this.freeze(target);
            if (this.fieldTicks % 20 == 0) {
                this.damageTarget(target, 1000.0F);
            }
        }
    }

    private void tickGreenField() {
        Vec3 center = this.position();
        AABB area = AABB.ofSize(center, 16.0D, 16.0D, 16.0D);
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, area,
                candidate -> candidate.isAlive() && candidate.distanceToSqr(center) <= 64.0D
                        && this.isAlly(candidate) && !GojoDamage.isProtectedPlayer(candidate))) {
            entity.setHealth(entity.getMaxHealth());
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 3, 4, true, false, false));
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3, 4, true, false, false));
        }
    }

    private void freeze(Mob mob) {
        this.frozenMobs.computeIfAbsent(mob.getUUID(), id -> new FrozenMobState(
                mob, mob.isNoAi(), mob.isNoGravity(), mob.getDeltaMovement(), mob.position()));
        FrozenMobState state = this.frozenMobs.get(mob.getUUID());
        mob.getNavigation().stop();
        mob.setNoAi(true);
        mob.setNoGravity(true);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.setPos(state.position.x, state.position.y, state.position.z);
        mob.hurtMarked = true;
    }

    private void restoreFrozenMobs() {
        for (FrozenMobState state : this.frozenMobs.values()) {
            Mob mob = state.mob;
            if (mob.isAlive()) {
                mob.setNoAi(state.noAi);
                mob.setNoGravity(state.noGravity);
                mob.setDeltaMovement(state.velocity);
                mob.hurtMarked = true;
            }
        }
        this.frozenMobs.clear();
    }

    private void damageTarget(LivingEntity target, float damage) {
        GojoDamage.pierce(target, GojoDamage.hollowRainbow(this.level(), this, this.getOwner()), damage);
    }

    private java.util.List<LivingEntity> enemiesInRadius(Vec3 center, double radius) {
        double diameter = radius * 2.0D;
        return this.level().getEntitiesOfClass(LivingEntity.class,
                AABB.ofSize(center, diameter, diameter, diameter),
                target -> target.distanceToSqr(center) <= radius * radius && this.isEnemy(target));
    }

    private boolean isEnemy(LivingEntity target) {
        Entity owner = this.getOwner();
        if (!target.isAlive() || target == owner || target instanceof Gojo500MEntity
                || target instanceof Player || GojoDamage.isProtectedPlayer(target)) {
            return false;
        }
        if (owner != null && target.isAlliedTo(owner)) {
            return false;
        }
        if (owner instanceof Gojo500MEntity gojo) {
            return gojo.isEnemyTarget(target);
        }
        return target instanceof Enemy || target instanceof Mob mob && mob.getTarget() != null;
    }

    private boolean isAlly(LivingEntity target) {
        Entity owner = this.getOwner();
        return target instanceof Player || owner != null && target.isAlliedTo(owner) || !this.isEnemy(target);
    }

    private void spawnOrbParticles() {
        Technique technique = this.getTechnique();
        for (int i = 0; i < 10; i++) {
            double y = 1.0D - 2.0D * ((i + 0.5D) / 10.0D);
            double ring = Math.sqrt(1.0D - y * y);
            double angle = i * 2.399963D + this.tickCount * 0.16D;
            double x = Math.cos(angle) * ring;
            double z = Math.sin(angle) * ring;
            Vec3 offset = new Vec3(x, y, z).scale(0.62D);
            this.level().addParticle(new DustParticleOptions(technique.color, 1.15F),
                    this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z,
                    x * 0.025D, y * 0.025D, z * 0.025D);
        }
    }

    private void spawnFieldParticles() {
        Technique technique = this.getTechnique();
        for (int i = 0; i < 5; i++) {
            double angle = this.tickCount * 0.12D + Math.PI * 2.0D * i / 5.0D;
            double x = this.getX() + Math.cos(angle) * 1.3D;
            double z = this.getZ() + Math.sin(angle) * 1.3D;
            this.level().addParticle(new DustParticleOptions(technique.color, 1.3F),
                    x, this.getY() + 0.12D + (i % 3) * 0.18D, z, 0.0D, 0.02D, 0.0D);
        }
        this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0D, 0.025D, 0.0D);
    }

    private static final class FrozenMobState {
        private final Mob mob;
        private final boolean noAi;
        private final boolean noGravity;
        private final Vec3 velocity;
        private final Vec3 position;

        private FrozenMobState(Mob mob, boolean noAi, boolean noGravity, Vec3 velocity, Vec3 position) {
            this.mob = mob;
            this.noAi = noAi;
            this.noGravity = noGravity;
            this.velocity = velocity;
            this.position = position;
        }
    }

    public enum Technique {
        RED(0.98F, 0.08F, 0.06F, 0xFA1510, 0.65F),
        BLUE(0.08F, 0.38F, 1.0F, 0x1461FF, 0.85F),
        YELLOW(1.0F, 0.78F, 0.08F, 0xFFC814, 1.15F),
        GREEN(0.08F, 0.95F, 0.38F, 0x14F260, 1.25F),
        ORANGE(1.0F, 0.3F, 0.04F, 0xFF4D0A, 0.75F);

        private final Vector3f color;
        private final int rgb;
        private final float soundPitch;

        Technique(float red, float green, float blue, int rgb, float soundPitch) {
            this.color = new Vector3f(red, green, blue);
            this.rgb = rgb;
            this.soundPitch = soundPitch;
        }

        public int rgb() {
            return this.rgb;
        }

    }
}
