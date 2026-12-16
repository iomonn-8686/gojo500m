package com.gojo500m.item;

import com.gojo500m.block.FiveHundredMillionButtonBlock;
import com.gojo500m.entity.Gojo500MEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class FiveHundredMillionButtonItem extends BlockItem {
    public FiveHundredMillionButtonItem(FiveHundredMillionButtonBlock block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player,
                                                   net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hasNearbyGojo(level, player)) {
            FiveHundredMillionButtonBlock.activate(level, player);
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && hasNearbyGojo(context.getLevel(), player)) {
            FiveHundredMillionButtonBlock.activate(context.getLevel(), player);
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof Gojo500MEntity && hasNearbyGojo(player.level(), player)) {
            FiveHundredMillionButtonBlock.activate(player.level(), player);
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return super.interactLivingEntity(stack, player, target, hand);
    }

    private static boolean hasNearbyGojo(Level level, Player player) {
        return !level.getEntitiesOfClass(Gojo500MEntity.class, player.getBoundingBox().inflate(8.0D),
                gojo -> gojo.isAlive() && gojo.distanceToSqr(player) <= 64.0D).isEmpty();
    }
}
