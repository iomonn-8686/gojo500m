package com.gojo500m.item;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.ModEntities;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Gojo500MMod.MODID);

    public static final RegistryObject<Item> GOJO_500M_SPAWN_EGG = ITEMS.register("gojo_500m_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GOJO_500M, 0xF4F7FB, 0x121218, new Item.Properties()));

    private ModItems() {
    }
}
