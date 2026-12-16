package com.gojo500m.block;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.Gojo500MEntity;
import com.gojo500m.entity.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FiveHundredMillionButtonBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 4.0D, 13.0D);
    private static final String COOLDOWN_KEY = "gojo500mFiveHundredMillionButtonCooldown";

    public FiveHundredMillionButtonBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos,
                               CollisionContext context) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        activate(level, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        super.stepOn(level, pos, state, entity);
        if (entity instanceof Player player) {
            activate(level, player);
        }
    }

    public static boolean activate(Level level, Player player) {
        return activate(level, player, null);
    }

    public static boolean activateOnNormalGojo(Level level, Player player, Entity normalGojo) {
        if (!normalGojo.isAlive() || normalGojo instanceof Gojo500MEntity) {
            return false;
        }
        return activate(level, player, normalGojo);
    }

    private static boolean activate(Level level, Player player, @Nullable Entity normalGojo) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)
                || !(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }

        long now = level.getGameTime();
        long nextUse = player.getPersistentData().getLong(COOLDOWN_KEY);
        if (now < nextUse) {
            return false;
        }
        player.getPersistentData().putLong(COOLDOWN_KEY, now + 100L);

        boolean success = player.getRandom().nextFloat() < 0.3F;
        if (normalGojo != null) {
            if (success) {
                serverPlayer.connection.send(new ClientboundSetTitleTextPacket(
                        Component.literal("５億年を体験（大成功！）")
                                .setStyle(Style.EMPTY.withColor(0xFFAA00).withBold(true))));
                serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(
                        Component.literal("……記憶が消え、100万円が手に入った")));
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                        SoundSource.PLAYERS, 1.0F, 1.0F);
            } else {
                serverPlayer.connection.send(new ClientboundSetTitleTextPacket(
                        Component.literal("５億年を体験（記憶残留……）")
                                .setStyle(Style.EMPTY.withColor(0xFF5555).withBold(true))));
                serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(
                        Component.literal("……5億年の記憶が刻まれ、五条悟が覚醒した！")));
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, normalGojo.getX(),
                        normalGojo.getY() + normalGojo.getBbHeight() * 0.5D, normalGojo.getZ(),
                        1, 0.0D, 0.0D, 0.0D, 0.0D);
                serverLevel.sendParticles(ParticleTypes.END_ROD, normalGojo.getX(),
                        normalGojo.getY() + normalGojo.getBbHeight() * 0.5D, normalGojo.getZ(),
                        35, 0.7D, 0.9D, 0.7D, 0.15D);
                serverLevel.playSound(null, normalGojo.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                        SoundSource.PLAYERS, 1.4F, 0.8F);
                serverLevel.playSound(null, normalGojo.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                        SoundSource.PLAYERS, 2.0F, 0.7F);
                transformGojo(serverLevel, normalGojo);
            }
        } else if (success) {
            serverPlayer.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("５億年を体験").setStyle(Style.EMPTY.withColor(0xFFAA00).withBold(true))));
            serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal("……記憶が消え、100万円が手に入った")));
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP,
                    SoundSource.PLAYERS, 1.0F, 1.0F);
        } else {
            serverPlayer.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("５億年を体験）").setStyle(Style.EMPTY.withColor(0xFF5555).withBold(true))));
            serverPlayer.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal("……5億年の記憶が残ったまま100万円を手に入れた")));
            player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, true));
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.PLAYERS, 0.8F, 1.0F);
        }

        for (int i = 0; i < 3; i++) {
            ItemStack emeralds = new ItemStack(Items.EMERALD, 64);
            serverLevel.addFreshEntity(new ItemEntity(serverLevel, player.getX(), player.getY(), player.getZ(), emeralds));
        }
        return true;
    }

    private static void transformGojo(ServerLevel level, Entity normalGojo) {
        Gojo500MEntity awakened = ModEntities.GOJO_500M.get().create(level);
        if (awakened == null) {
            Gojo500MMod.LOGGER.error("Could not create awakened Gojo entity for transformation");
            return;
        }

        awakened.moveTo(normalGojo.getX(), normalGojo.getY(), normalGojo.getZ(),
                normalGojo.getYRot(), normalGojo.getXRot());
        if (normalGojo instanceof LivingEntity living) {
            for (MobEffectInstance effect : living.getActiveEffects()) {
                awakened.addEffect(new MobEffectInstance(effect));
            }
        }
        awakened.finalizeSpawn(level, level.getCurrentDifficultyAt(normalGojo.blockPosition()),
                MobSpawnType.EVENT, null, null);
        if (normalGojo instanceof LivingEntity living) {
            for (EquipmentSlot slot : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS, EquipmentSlot.FEET)) {
                awakened.setItemSlot(slot, living.getItemBySlot(slot).copy());
            }
        }
        if (level.addFreshEntity(awakened)) {
            normalGojo.discard();
        } else {
            Gojo500MMod.LOGGER.error("Could not add awakened Gojo entity during transformation");
        }
    }
}
