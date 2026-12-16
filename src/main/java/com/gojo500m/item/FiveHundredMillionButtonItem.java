package com.gojo500m.item;

import com.gojo500m.block.FiveHundredMillionButtonBlock;
import com.gojo500m.Gojo500MMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.Locale;

public class FiveHundredMillionButtonItem extends BlockItem {
    public FiveHundredMillionButtonItem(FiveHundredMillionButtonBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player,
                                                   net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Entity gojo = findNearbyGojo(level, player);
        if (gojo != null) {
            FiveHundredMillionButtonBlock.activateOnNormalGojo(level, player, gojo);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Entity gojo = player == null ? null : findNearbyGojo(context.getLevel(), player);
        if (gojo != null) {
            FiveHundredMillionButtonBlock.activateOnNormalGojo(context.getLevel(), player, gojo);
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        Entity gojo = findNearbyGojo(player.level(), player);
        if (gojo != null) {
            FiveHundredMillionButtonBlock.activateOnNormalGojo(player.level(), player, gojo);
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    @Nullable
    private static Entity findNearbyGojo(Level level, Player player) {
        return level.getEntitiesOfClass(Entity.class, player.getBoundingBox().inflate(10.0D),
                        entity -> entity != player && entity.isAlive() && entity.distanceToSqr(player) <= 100.0D
                                && isExternalGojo(entity))
                .stream()
                .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(player)))
                .orElse(null);
    }

    private static boolean isExternalGojo(Entity entity) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return id != null && !Gojo500MMod.MODID.equals(id.getNamespace())
                && id.toString().toLowerCase(Locale.ROOT).contains("gojo");
    }
}
