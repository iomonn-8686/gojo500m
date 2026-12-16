package com.gojo500m.block;

import com.gojo500m.Gojo500MMod;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Gojo500MMod.MODID);

    public static final RegistryObject<FiveHundredMillionButtonBlock> FIVE_HUNDRED_MILLION_BUTTON = BLOCKS.register(
            "five_hundred_million_button",
            () -> new FiveHundredMillionButtonBlock(BlockBehaviour.Properties.of()
                    .strength(0.5F)
                    .noOcclusion()
                    .isRedstoneConductor((state, level, pos) -> false)));

    private ModBlocks() {
    }
}
