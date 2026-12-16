package com.gojo500m.item;

import com.gojo500m.entity.TechniqueOrbEntity;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class TechniqueOrbItem extends Item {
    private final TechniqueOrbEntity.Technique technique;

    public TechniqueOrbItem(TechniqueOrbEntity.Technique technique, Properties properties) {
        super(properties);
        this.technique = technique;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            TechniqueOrbEntity.shoot(player, null, this.technique);
        }
        player.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
