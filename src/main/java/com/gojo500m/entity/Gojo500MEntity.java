package com.gojo500m.entity;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.combat.GojoDamage;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class Gojo500MEntity extends Monster {
    private static final EntityDataAccessor<Integer> ANIM_STATE =
            SynchedEntityData.defineId(Gojo500MEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ANIM_TICKS =
            SynchedEntityData.defineId(Gojo500MEntity.class, EntityDataSerializers.INT);
    private static final String JUJUTSUCRAFT_NAMESPACE = "jujutsucraft";
    private static final String AI_GOJO_PROCEDURE =
            "net.mcreator.jujutsucraft.procedures.AIGojoSchoolDaysProcedure";
    private static final String CURSED_TECHNIQUE_GOJO_PROCEDURE =
            "net.mcreator.jujutsucraft.procedures.CursedTechniqueGojoProcedure";
    private static final String GOJO_HURT_PROCEDURE =
            "net.mcreator.jujutsucraft.procedures.GojoSatoruSchoolDaysEntityIsHurtProcedure";
    private static final String SET_TAG_PROCEDURE =
            "net.mcreator.jujutsucraft.procedures.SetTagJujutsuSorcererProcedure";
    private int rainbowCooldown;
    private int blackFlashCooldown;
    private int rainbowShotsRemaining;
    private int blackFlashHitsRemaining;
    private int rainbowNextShot = -1;
    private int blackFlashNextHit = -1;
    private int techniqueCooldown;
    private int techniqueIndex;
    private int domainCooldown;
    private int domainTicksRemaining;
    private int domainElapsedTicks;
    private final Map<UUID, DomainMobState> domainLockedMobs = new HashMap<>();
    private boolean jujutsuEffectsResolved;
    private List<MobEffect> infinityEffects = List.of();
    private List<MobEffect> sixEyesEffects = List.of();
    private List<MobEffect> reverseEffects = List.of();
    private int animTicksRemaining;
    private static final String REVERSE_SUPPRESSION_KEY = "gojo500m_reverse_suppression_until";

    public Gojo500MEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 500;
        this.setHealth(this.getMaxHealth());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIM_STATE, 0);
        this.entityData.define(ANIM_TICKS, 0);
    }

    public int getAnimState() {
        return this.entityData.get(ANIM_STATE);
    }

    public int getAnimTicks() {
        return this.entityData.get(ANIM_TICKS);
    }

    public void setAnimation(int state, int ticks) {
        if (this.level().isClientSide) {
            return;
        }
        this.entityData.set(ANIM_STATE, state);
        this.entityData.set(ANIM_TICKS, ticks);
        this.animTicksRemaining = ticks;
    }

    private void tickAnimation() {
        if (this.level().isClientSide) {
            return;
        }
        if (this.animTicksRemaining > 0) {
            this.animTicksRemaining--;
            this.entityData.set(ANIM_TICKS, this.animTicksRemaining);
            if (this.animTicksRemaining == 0) {
                this.entityData.set(ANIM_STATE, 0);
            }
            return;
        }
        this.entityData.set(ANIM_STATE, 0);
        this.entityData.set(ANIM_TICKS, 0);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 10000.0D)
                .add(Attributes.ATTACK_DAMAGE, 100.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.45D)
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
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 5, false, false, this::isEnemyTarget));
    }

    public boolean isEnemyTarget(LivingEntity other) {
        if (!other.isAlive() || other == this || other instanceof Gojo500MEntity || other.isSpectator()) {
            return false;
        }
        if (other.isAlliedTo(this)) {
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
        this.equipGojoGear();
        invokeJujutsuCraftProcedure(SET_TAG_PROCEDURE);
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
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && isJujutsuCraftHeadwear(held)) {
            if (!this.level().isClientSide) {
                ItemStack headwear = held.copy();
                headwear.setCount(1);
                this.setItemSlot(EquipmentSlot.HEAD, headwear);
                this.setDropChance(EquipmentSlot.HEAD, 0.0F);
                if (!player.getAbilities().instabuild) {
                    held.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isSpearOfHeavenSource(source)) {
            this.getPersistentData().putLong(REVERSE_SUPPRESSION_KEY,
                    this.level().getGameTime() + 100L);
        }
        invokeJujutsuCraftProcedure(GOJO_HURT_PROCEDURE);
        this.setAnimation(12, 8);
        return super.hurt(source, amount);
    }

    private boolean isSpearOfHeavenSource(DamageSource source) {
        String searchable = source.getMsgId();
        Entity sourceEntity = source.getEntity();
        if (sourceEntity instanceof LivingEntity living) {
            searchable += " " + living.getMainHandItem().getItem().getDescriptionId();
            searchable += " " + living.getMainHandItem().getDisplayName().getString();
        }
        searchable = searchable.toLowerCase(Locale.ROOT);
        return containsAny(searchable, "spear", "heaven", "天の逆鉾", "てんのさかほこ");
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            this.tickAnimation();
            this.tickReverseTechnique();
            invokeJujutsuCraftProcedure(AI_GOJO_PROCEDURE);
            if (this.getPersistentData().getDouble("skill") != 0.0D) {
                invokeJujutsuCraftProcedure(CURSED_TECHNIQUE_GOJO_PROCEDURE);
            }
            if (this.tickCount % 20 == 0) {
                this.refreshEnhancedEffects();
            }
            if (this.getHealth() < this.getMaxHealth() * 0.3F && this.getAnimState() == 0) {
                this.setAnimation(2, 12);
            }
        }
    }

    private void tickReverseTechnique() {
        if (this.getHealth() >= this.getMaxHealth()
                || this.level().getGameTime() < this.getPersistentData().getLong(REVERSE_SUPPRESSION_KEY)) {
            return;
        }

        this.resolveJujutsuEffects();
        for (MobEffect effect : this.reverseEffects) {
            this.addEffect(new MobEffectInstance(effect, 25, 0, true, false, false));
        }

        if (this.tickCount % 10 == 0) {
            this.setHealth(Math.min(this.getMaxHealth(), this.getHealth() + 600.0F));
        }

        if (this.tickCount % 40 == 0) {
            this.setAnimation(2, 12);
            if (this.level() instanceof ServerLevel server) {
                double x = this.getX();
                double y = this.getY() + this.getBbHeight() * 0.65D;
                double z = this.getZ();
                server.sendParticles(ParticleTypes.END_ROD, x, y, z, 24,
                        0.55D, 0.8D, 0.55D, 0.08D);
                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 20,
                        0.45D, 0.7D, 0.45D, 0.04D);
                server.playSound(null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                        SoundSource.HOSTILE, 0.8F, 1.35F);
            }
        }
    }

    private void refreshEnhancedEffects() {
        this.resolveJujutsuEffects();
        this.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 25, 0, true, false, false));
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 25, 1, true, false, false));
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 25, 9, true, false, false));
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 25, 2, true, false, false));
        ResourceLocation cursedTechniqueId = new ResourceLocation(JUJUTSUCRAFT_NAMESPACE, "cursed_technique");
        MobEffect cursedTechnique = ForgeRegistries.MOB_EFFECTS.getValue(cursedTechniqueId);
        if (cursedTechnique != null) {
            this.addEffect(new MobEffectInstance(cursedTechnique, 25, 0, true, false, false));
        }
        for (MobEffect effect : this.infinityEffects) {
            this.addEffect(new MobEffectInstance(effect, 25, 0, true, false, false));
        }
        for (MobEffect effect : this.sixEyesEffects) {
            this.addEffect(new MobEffectInstance(effect, 25, 9, true, false, false));
        }
    }

    private void resolveJujutsuEffects() {
        if (this.jujutsuEffectsResolved) {
            return;
        }
        List<MobEffect> infinity = new ArrayList<>();
        List<MobEffect> sixEyes = new ArrayList<>();
        List<MobEffect> reverse = new ArrayList<>();
        for (MobEffect effect : ForgeRegistries.MOB_EFFECTS.getValues()) {
            ResourceLocation id = ForgeRegistries.MOB_EFFECTS.getKey(effect);
            if (id == null || !JUJUTSUCRAFT_NAMESPACE.equals(id.getNamespace())) {
                continue;
            }
            String searchableName = (id.getPath() + " " + effect.getDescriptionId() + " "
                    + Component.translatable(effect.getDescriptionId()).getString()).toLowerCase(Locale.ROOT);
            if (containsAny(searchableName, "infinity", "mukagen", "無下限")) {
                infinity.add(effect);
            }
            if (containsAny(searchableName, "six_eyes", "sixeyes", "rikugan", "六眼")) {
                sixEyes.add(effect);
            }
            if (containsAny(searchableName, "reverse", "rct", "反転")
                    && !containsAny(searchableName, "cooldown", "クールダウン", "待機")) {
                reverse.add(effect);
            }
        }
        this.infinityEffects = List.copyOf(infinity);
        this.sixEyesEffects = List.copyOf(sixEyes);
        this.reverseEffects = List.copyOf(reverse);
        this.jujutsuEffectsResolved = true;
    }

    private void invokeJujutsuCraftProcedure(String className) {
        try {
            Class<?> procedureClass = Class.forName(className);
            for (Method method : procedureClass.getDeclaredMethods()) {
                if (!Modifier.isStatic(method.getModifiers()) || method.getParameterCount() != 5) {
                    continue;
                }
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (!parameterTypes[0].isAssignableFrom(this.level().getClass())
                        && !parameterTypes[0].isAssignableFrom(ServerLevel.class)
                        && parameterTypes[0] != net.minecraft.world.level.Level.class) {
                    continue;
                }
                if (!"execute".equals(method.getName())) {
                    continue;
                }
                if (parameterTypes[1] != double.class || parameterTypes[2] != double.class
                        || parameterTypes[3] != double.class || !Entity.class.isAssignableFrom(parameterTypes[4])) {
                    continue;
                }
                method.setAccessible(true);
                try {
                    method.invoke(null, this.level(), this.getX(), this.getY(), this.getZ(), this);
                } catch (InvocationTargetException | IllegalArgumentException reflectionFailure) {
                    Gojo500MMod.LOGGER.debug("Jujutsu Craft procedure {} invoke failed", className,
                            reflectionFailure);
                }
                return;
            }
        } catch (ClassNotFoundException missingProcedure) {
            Gojo500MMod.LOGGER.debug("Jujutsu Craft procedure unavailable: {}", className,
                    missingProcedure);
        } catch (ReflectiveOperationException missingProcedure) {
            Gojo500MMod.LOGGER.debug("Jujutsu Craft procedure unavailable: {}", className,
                    missingProcedure);
        }
    }

    private static boolean containsAny(String value, String... names) {
        for (String name : names) {
            if (value.contains(name)) {
                return true;
            }
        }
        return false;
    }

    private void equipGojoGear() {
        this.equipRandomGojoHeadwear();
        this.equipGojoItem(EquipmentSlot.CHEST);
        this.equipGojoItem(EquipmentSlot.LEGS);
        this.equipGojoItem(EquipmentSlot.FEET);
    }

    private void equipRandomGojoHeadwear() {
        int style = this.random.nextInt(4);
        if (style == 3) {
            this.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            this.setDropChance(EquipmentSlot.HEAD, 0.0F);
            return;
        }

        String[][] styles = {
                {"glasses", "sunglasses", "サングラス"},
                {"bandage", "包帯"},
                {"blindfold", "eye_mask", "目隠し"}
        };
        ItemStack headwear = this.findHeadwear(styles[style]);
        this.setItemSlot(EquipmentSlot.HEAD, headwear);
        this.setDropChance(EquipmentSlot.HEAD, 0.0F);
    }

    private ItemStack findHeadwear(String... terms) {
        List<ItemStack> matches = ForgeRegistries.ITEMS.getEntries().stream()
                .filter(entry -> JUJUTSUCRAFT_NAMESPACE.equals(entry.getKey().getNamespace()))
                .filter(entry -> isEligibleHeadwear(entry.getKey().getPath(), entry.getValue(), terms))
                .map(entry -> new ItemStack(entry.getValue()))
                .toList();
        return matches.isEmpty() ? ItemStack.EMPTY : matches.get(this.random.nextInt(matches.size()));
    }

    private void equipGojoItem(EquipmentSlot slot) {
        ItemStack stack = ForgeRegistries.ITEMS.getEntries().stream()
                .filter(entry -> JUJUTSUCRAFT_NAMESPACE.equals(entry.getKey().getNamespace()))
                .filter(entry -> entry.getValue() instanceof ArmorItem armor
                        && armor.getEquipmentSlot() == slot)
                .filter(entry -> isGojoWearable(entry.getKey().getPath(), entry.getValue()))
                .sorted(Comparator.comparingInt(entry ->
                        -wearableMatchScore(entry.getKey().getPath(), entry.getValue())))
                .map(entry -> new ItemStack(entry.getValue()))
                .findFirst()
                .orElse(ItemStack.EMPTY);
        if (!stack.isEmpty()) {
            this.setItemSlot(slot, stack);
            this.setDropChance(slot, 0.0F);
        }
    }

    private static boolean isEligibleHeadwear(String path, Item item, String... terms) {
        if (!(item instanceof ArmorItem armor) || armor.getEquipmentSlot() != EquipmentSlot.HEAD) {
            return false;
        }
        String searchableName = (path + " " + item.getDescriptionId() + " "
                + Component.translatable(item.getDescriptionId()).getString()).toLowerCase(Locale.ROOT);
        if (containsAny(searchableName, "miguel", "hat", "cap", "beret", "helmet")) {
            return false;
        }
        return containsAny(searchableName, terms);
    }

    public static boolean isJujutsuCraftHeadwear(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof ArmorItem armor)
                || armor.getEquipmentSlot() != EquipmentSlot.HEAD) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !JUJUTSUCRAFT_NAMESPACE.equals(id.getNamespace())) {
            return false;
        }
        String searchableName = (id.getPath() + " " + stack.getItem().getDescriptionId() + " "
                + Component.translatable(stack.getItem().getDescriptionId()).getString()).toLowerCase(Locale.ROOT);
        return !containsAny(searchableName, "miguel", "hat", "cap", "beret", "helmet")
                && containsAny(searchableName, "glasses", "sunglasses", "サングラス",
                "bandage", "包帯", "blindfold", "eye_mask", "目隠し");
    }

    private static boolean isGojoWearable(String path, Item item) {
        String searchableName = (path + " " + item.getDescriptionId() + " "
                + Component.translatable(item.getDescriptionId()).getString()).toLowerCase(Locale.ROOT);
        return containsAny(searchableName, "gojo", "satoru", "五条", "ごじょう")
                || containsAny(searchableName, "jujutsu_high", "high_school", "uniform", "gakuran",
                "高専", "制服");
    }

    private static int wearableMatchScore(String path, Item item) {
        String searchableName = (path + " " + item.getDescriptionId() + " "
                + Component.translatable(item.getDescriptionId()).getString()).toLowerCase(Locale.ROOT);
        int score = 0;
        if (containsAny(searchableName, "gojo", "satoru", "五条", "ごじょう")) {
            score += 100;
        }
        if (containsAny(searchableName, "jujutsu_high", "high_school", "uniform", "gakuran",
                "高専", "制服")) {
            score += 25;
        }
        return score;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        this.tickDomain();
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
        if (this.techniqueCooldown > 0) {
            this.techniqueCooldown--;
        }
        if (target == null || !target.isAlive()) {
            return;
        }
        double distance = this.distanceTo(target);
        if (distance > 20.0D && this.tickCount % 60 == 0) {
            this.setAnimation(11, 12);
        } else if (distance >= 4.0D && this.tickCount % 40 == 0) {
            this.setAnimation(10, 12);
        } else if (distance < 8.0D && this.tickCount % 50 == 0) {
            this.setAnimation(9, 12);
        }
        if (distance < 4.0D && this.blackFlashCooldown <= 0) {
            this.blackFlashHitsRemaining = 4;
            this.blackFlashNextHit = this.tickCount;
            this.tickBlackFlash(target);
        } else if (distance >= 4.0D) {
            if (this.rainbowCooldown <= 0) {
                this.rainbowShotsRemaining = 10;
                this.rainbowNextShot = this.tickCount;
                this.tickRainbow(target);
            } else if (this.techniqueCooldown <= 0) {
                TechniqueOrbEntity.Technique technique =
                        TechniqueOrbEntity.Technique.values()[this.techniqueIndex % TechniqueOrbEntity.Technique.values().length];
                TechniqueOrbEntity.shoot(this, target, technique);
                this.setAnimation(1, 12);
                this.techniqueIndex = (this.techniqueIndex + 1) % TechniqueOrbEntity.Technique.values().length;
                this.techniqueCooldown = 40;
            }
        }
    }

    private void tickDomain() {
        if (this.domainCooldown > 0) {
            this.domainCooldown--;
        }
        LivingEntity target = this.getTarget();
        if (this.domainTicksRemaining <= 0 && target != null && target.isAlive()
                && this.isEnemyTarget(target) && target.getMaxHealth() >= 80.0F && this.domainCooldown <= 0) {
            this.domainTicksRemaining = 160;
            this.domainElapsedTicks = 0;
            this.domainCooldown = 300;
            this.setAnimation(3, 20);
            this.level().playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN,
                    SoundSource.HOSTILE, 2.0F, 0.8F);
        }
        if (this.domainTicksRemaining <= 0) {
            return;
        }

        this.applyDomainEffects();
        this.spawnDomainDome();
        this.domainTicksRemaining--;
        this.domainElapsedTicks++;
        if (this.domainTicksRemaining == 0) {
            this.restoreDomainMobs();
        }
    }

    private void applyDomainEffects() {
        Vec3 center = this.position();
        double radius = 20.0D;
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(radius),
                candidate -> candidate.isAlive() && candidate != this
                        && candidate.distanceToSqr(center) <= radius * radius)) {
            if (this.isDomainAlly(entity)) {
                entity.setHealth(entity.getMaxHealth());
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 3, 4, true, false, false));
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3, 4, true, false, false));
                continue;
            }
            if (!(entity instanceof Mob mob) || !this.isEnemyTarget(entity)) {
                continue;
            }
            this.lockDomainMob(mob);
            if ((this.domainElapsedTicks + 1) % 20 == 0) {
                GojoDamage.pierce(entity, GojoDamage.hollowRainbow(this.level(), this, this), 2000.0F);
            }
        }
    }

    private boolean isDomainAlly(LivingEntity entity) {
        return entity instanceof Player || entity.isAlliedTo(this) || !this.isEnemyTarget(entity);
    }

    private void lockDomainMob(Mob mob) {
        this.domainLockedMobs.computeIfAbsent(mob.getUUID(), id -> new DomainMobState(
                mob, mob.isNoAi(), mob.isNoGravity(), mob.getDeltaMovement(), mob.position(), mob.getTarget()));
        DomainMobState state = this.domainLockedMobs.get(mob.getUUID());
        mob.getNavigation().stop();
        mob.setTarget(null);
        mob.setNoAi(true);
        mob.setNoGravity(true);
        mob.setDeltaMovement(Vec3.ZERO);
        mob.setPos(state.position.x, state.position.y, state.position.z);
        mob.hurtMarked = true;
    }

    private void restoreDomainMobs() {
        for (DomainMobState state : this.domainLockedMobs.values()) {
            Mob mob = state.mob;
            if (!mob.isAlive()) {
                continue;
            }
            mob.setNoAi(state.noAi);
            mob.setNoGravity(state.noGravity);
            mob.setDeltaMovement(state.velocity);
            if (state.target != null && state.target.isAlive()) {
                mob.setTarget(state.target);
            }
            mob.hurtMarked = true;
        }
        this.domainLockedMobs.clear();
    }

    private void spawnDomainDome() {
        if (!(this.level() instanceof ServerLevel server)) {
            return;
        }
        int[] colors = {0x101018, 0xF5F5FF, 0xEF3030, 0xFF9A20, 0xF7EF30, 0x32ED70, 0x338CFF, 0xA43BFF};
        for (int i = 0; i < 24; i++) {
            Vec3 direction = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(),
                    this.random.nextGaussian()).normalize();
            Vec3 point = this.position().add(direction.scale(20.0D));
            int color = colors[this.random.nextInt(colors.length)];
            Vector3f rgb = new Vector3f((color >> 16 & 255) / 255.0F,
                    (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
            server.sendParticles(new DustParticleOptions(rgb, 1.15F), point.x, point.y, point.z,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (this.random.nextInt(3) == 0) {
            Vec3 inside = this.position().add((this.random.nextDouble() - 0.5D) * 32.0D,
                    (this.random.nextDouble() - 0.5D) * 32.0D,
                    (this.random.nextDouble() - 0.5D) * 32.0D);
            server.sendParticles(ParticleTypes.REVERSE_PORTAL, inside.x, inside.y, inside.z,
                    3, 0.3D, 0.3D, 0.3D, 0.03D);
            server.sendParticles(ParticleTypes.END_ROD, inside.x, inside.y, inside.z,
                    2, 0.2D, 0.2D, 0.2D, 0.01D);
        }
    }

    private static final class DomainMobState {
        private final Mob mob;
        private final boolean noAi;
        private final boolean noGravity;
        private final Vec3 velocity;
        private final Vec3 position;
        @Nullable
        private final LivingEntity target;

        private DomainMobState(Mob mob, boolean noAi, boolean noGravity, Vec3 velocity,
                               Vec3 position, @Nullable LivingEntity target) {
            this.mob = mob;
            this.noAi = noAi;
            this.noGravity = noGravity;
            this.velocity = velocity;
            this.position = position;
            this.target = target;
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
        this.setAnimation(1, 12);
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
            this.setAnimation(this.blackFlashHitsRemaining == 1 ? 8 : (this.blackFlashHitsRemaining == 2 ? 5 : 4), 10);
            this.applyBlackFlashHit(target);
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
        server.sendParticles(ParticleTypes.SQUID_INK, x, y, z, 48, 0.55D, 0.6D, 0.55D, 0.08D);
        server.sendParticles(new DustParticleOptions(new Vector3f(0.008F, 0.008F, 0.015F), 2.1F),
                x, y, z, 54, 0.5D, 0.55D, 0.5D, 0.06D);
        server.sendParticles(new DustParticleOptions(new Vector3f(0.82F, 0.015F, 0.025F), 2.0F),
                x, y, z, 54, 0.55D, 0.6D, 0.55D, 0.1D);
        server.sendParticles(ParticleTypes.CRIT, x, y, z, 44, 0.65D, 0.7D, 0.65D, 0.35D);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 32, 0.6D, 0.65D, 0.6D, 0.18D);

        for (int i = 0; i < 16; i++) {
            double angle = Math.PI * 2.0D * i / 16.0D;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            server.sendParticles(ParticleTypes.CRIT, x + dx * 0.45D, y, z + dz * 0.45D,
                    2, dx * 0.18D, 0.12D, dz * 0.18D, 0.18D);
        }

        server.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                SoundSource.HOSTILE, 1.25F, 0.85F);
        server.playSound(null, target.blockPosition(), SoundEvents.GLASS_BREAK,
                SoundSource.HOSTILE, 1.4F, 0.65F);
        server.playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND,
                SoundSource.HOSTILE, 1.3F, 0.7F);
    }

    private void applyBlackFlashHit(LivingEntity target) {
        GojoDamage.pierce(target, GojoDamage.blackFlash(this.level(), this), 500.0F);
        Vec3 away = target.position().subtract(this.position());
        away = new Vec3(away.x, 0.0D, away.z);
        if (away.lengthSqr() < 1.0E-4D) {
            away = new Vec3(this.getLookAngle().x, 0.0D, this.getLookAngle().z);
        }
        if (away.lengthSqr() > 1.0E-4D) {
            away = away.normalize();
        }
        target.setDeltaMovement(target.getDeltaMovement().add(away.scale(4.4D)).add(0.0D, 0.9D, 0.0D));
        target.hurtMarked = true;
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
        tag.putInt("TechniqueCooldown", this.techniqueCooldown);
        tag.putInt("TechniqueIndex", this.techniqueIndex);
        tag.putInt("DomainCooldown", this.domainCooldown);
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
        this.techniqueCooldown = tag.getInt("TechniqueCooldown");
        this.techniqueIndex = tag.getInt("TechniqueIndex");
        this.domainCooldown = tag.getInt("DomainCooldown");
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        if (!(entity instanceof LivingEntity target) || !this.isEnemyTarget(target)) {
            return false;
        }
        this.swing(InteractionHand.MAIN_HAND);
        this.setAnimation(this.tickCount % 2 == 0 ? 4 : 6, 8);
        this.applyBlackFlashHit(target);
        this.burstBlackFlash(target);
        return true;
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
