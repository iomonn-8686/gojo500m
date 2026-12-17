package com.gojo500m.combat;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.Gojo500MEntity;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class GojoDamage {
    public static final ResourceKey<DamageType> HOLLOW_RAINBOW = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(Gojo500MMod.MODID, "hollow_rainbow"));
    public static final ResourceKey<DamageType> BLACK_FLASH = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(Gojo500MMod.MODID, "black_flash"));

    private GojoDamage() {
    }

    public static DamageSource hollowRainbow(Level level, Entity direct, @Nullable Entity owner) {
        return source(level, HOLLOW_RAINBOW, direct, owner);
    }

    public static DamageSource blackFlash(Level level, Entity attacker) {
        return source(level, BLACK_FLASH, attacker, attacker);
    }

    public static void pierce(LivingEntity target, DamageSource source, float amount) {
        if (!target.isAlive() || target instanceof Gojo500MEntity || isProtectedPlayer(target)) {
            return;
        }
        target.setAbsorptionAmount(0.0F);
        target.invulnerableTime = 0;
        target.hurtTime = 0;
        float before = target.getHealth();
        target.hurt(source, amount);
        if (!target.isAlive()) {
            return;
        }
        if (target.getHealth() > before - amount + 0.5F) {
            target.setHealth(before - amount);
            if (target.getHealth() <= 0.0F && !target.isDeadOrDying()) {
                target.die(source);
            }
        }
    }

    public static boolean isProtectedPlayer(Entity entity) {
        return entity instanceof Player player && (player.isCreative() || player.isSpectator());
    }

    private static DamageSource source(Level level, ResourceKey<DamageType> key, @Nullable Entity direct, @Nullable Entity owner) {
        Holder<DamageType> holder = level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(key);
        return new DamageSource(holder, direct, owner);
    }
}
