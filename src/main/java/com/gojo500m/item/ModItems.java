package com.gojo500m.item;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.block.ModBlocks;
import com.gojo500m.entity.ModEntities;
import com.gojo500m.entity.TechniqueOrbEntity;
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

    public static final RegistryObject<Item> FIVE_HUNDRED_MILLION_BUTTON = ITEMS.register(
            "five_hundred_million_button",
            () -> new FiveHundredMillionButtonItem(ModBlocks.FIVE_HUNDRED_MILLION_BUTTON.get(), new Item.Properties()));

    public static final RegistryObject<TechniqueOrbItem> TECHNIQUE_RED = registerTechnique(
            "technique_red", TechniqueOrbEntity.Technique.RED);
    public static final RegistryObject<TechniqueOrbItem> TECHNIQUE_BLUE = registerTechnique(
            "technique_blue", TechniqueOrbEntity.Technique.BLUE);
    public static final RegistryObject<TechniqueOrbItem> TECHNIQUE_YELLOW = registerTechnique(
            "technique_yellow", TechniqueOrbEntity.Technique.YELLOW);
    public static final RegistryObject<TechniqueOrbItem> TECHNIQUE_GREEN = registerTechnique(
            "technique_green", TechniqueOrbEntity.Technique.GREEN);
    public static final RegistryObject<TechniqueOrbItem> TECHNIQUE_ORANGE = registerTechnique(
            "technique_orange", TechniqueOrbEntity.Technique.ORANGE);

    private static RegistryObject<TechniqueOrbItem> registerTechnique(
            String name, TechniqueOrbEntity.Technique technique) {
        return ITEMS.register(name, () -> new TechniqueOrbItem(technique, new Item.Properties()));
    }

    private ModItems() {
    }
}
