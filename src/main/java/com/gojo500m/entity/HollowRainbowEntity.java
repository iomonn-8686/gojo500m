package com.gojo500m.entity;

import com.gojo500m.combat.GojoDamage;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.jetbrains.annotations.Nullable;

public class HollowRainbowEntity extends ThrowableProjectile {
    private static final int[] RAINBOW_RGB = {
            0xFF2020, 0xFF8200, 0xFFFF20, 0x28FF45, 0x2580FF, 0xA020FF
    };
    private static final Vector3f[] RAINBOW = new Vector3f[] {
            new Vector3f(1.0F, 0.05F, 0.05F),
            new Vector3f(1.0F, 0.45F, 0.0F),
            new Vector3f(1.0F, 0.95F, 0.1F),
            new Vector3f(0.1F, 1.0F, 0.2F),
            new Vector3f(0.15F, 0.35F, 1.0F),
            new Vector3f(0.25F, 0.05F, 0.85F),
            new Vector3f(0.72F, 0.15F, 1.0F)
    };

    private int life;
    private boolean detonated;

    public HollowRainbowEntity(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setGlowingTag(true);
    }

    public HollowRainbowEntity(Level level, LivingEntity shooter) {
        super(ModEntities.HOLLOW_RAINBOW.get(), shooter, level);
        this.setNoGravity(true);
        this.setGlowingTag(true);
    }

    public static void shoot(Gojo500MEntity gojo, LivingEntity target) {
        Vec3 eye = gojo.getEyePosition();
        Vec3 aim = target.getBoundingBox().getCenter().subtract(eye);
        if (aim.lengthSqr() < 1.0E-4D) {
            aim = gojo.getLookAngle();
        }
        aim = aim.normalize();
        Vec3 start = eye.add(aim.scale(1.4D));
        HollowRainbowEntity orb = new HollowRainbowEntity(gojo.level(), gojo);
        orb.setPos(start.x, start.y - 0.1D, start.z);
        orb.shoot(aim.x, aim.y, aim.z, 2.6F, 0.0F);
        gojo.level().addFreshEntity(orb);
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    public boolean ignoreExplosion() {
        return true;
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 16384.0D;
    }

    public int getRainbowColor(float age) {
        float cycle = age / 20.0F;
        int segment = (int) Math.floor(cycle) % RAINBOW_RGB.length;
        float blend = cycle - (float) Math.floor(cycle);
        blend = blend * blend * (3.0F - 2.0F * blend);
        int from = RAINBOW_RGB[segment];
        int to = RAINBOW_RGB[(segment + 1) % RAINBOW_RGB.length];
        int red = interpolateChannel(from >> 16 & 255, to >> 16 & 255, blend);
        int green = interpolateChannel(from >> 8 & 255, to >> 8 & 255, blend);
        int blue = interpolateChannel(from & 255, to & 255, blend);
        return red << 16 | green << 8 | blue;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.detonated || this.isRemoved()) {
            return;
        }
        if (this.level().isClientSide) {
            this.spawnTrail();
            return;
        }
        this.life++;
        if (this.life > 80) {
            this.detonate(null);
        }
    }

    private void spawnTrail() {
        int particleCount = 21;
        for (int i = 0; i < particleCount; i++) {
            double y = 1.0D - 2.0D * ((i + 0.5D) / particleCount);
            double ring = Math.sqrt(1.0D - y * y);
            double angle = i * 2.399963D + this.tickCount * 0.11D;
            double nx = Math.cos(angle) * ring;
            double nz = Math.sin(angle) * ring;
            Vector3f color = RAINBOW[(i + this.tickCount / 3) % RAINBOW.length];
            double x = this.getX() + nx * 0.68D;
            double py = this.getY() + y * 0.68D;
            double z = this.getZ() + nz * 0.68D;
            this.level().addParticle(new DustParticleOptions(color, 1.25F), x, py, z,
                    nx * 0.025D, y * 0.025D, nz * 0.025D);
        }
        this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0D, 0.0D, 0.0D);
    }

    private static int interpolateChannel(int from, int to, float blend) {
        return Math.round(from + (to - from) * blend);
    }

    @Override
    protected void onHit(HitResult result) {
        this.detonate(result);
    }

    private void detonate(@Nullable HitResult result) {
        if (this.detonated || this.level().isClientSide) {
            return;
        }
        this.detonated = true;
        Vec3 pos = result != null ? result.getLocation() : this.position();
        Entity owner = this.getOwner();
        if (result instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity living) {
            GojoDamage.pierce(living, GojoDamage.hollowRainbow(this.level(), this, owner), 5000.0F);
        }
        AABB area = new AABB(pos, pos).inflate(8.0D);
        for (LivingEntity living : this.level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && entity != owner && !(entity instanceof Gojo500MEntity))) {
            if (result instanceof EntityHitResult entityHit && entityHit.getEntity() == living) {
                continue;
            }
            GojoDamage.pierce(living, GojoDamage.hollowRainbow(this.level(), this, owner), 5000.0F);
        }
        this.level().explode(owner, pos.x, pos.y, pos.z, 12.0F, Level.ExplosionInteraction.TNT);
        this.discard();
    }
}
