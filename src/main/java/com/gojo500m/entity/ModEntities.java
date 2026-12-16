package com.gojo500m.entity;

import com.gojo500m.Gojo500MMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = Gojo500MMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Gojo500MMod.MODID);

    public static final RegistryObject<EntityType<Gojo500MEntity>> GOJO_500M = ENTITY_TYPES.register("gojo_500m",
            () -> EntityType.Builder.of(Gojo500MEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(80)
                    .fireImmune()
                    .build("gojo_500m"));

    public static final RegistryObject<EntityType<HollowRainbowEntity>> HOLLOW_RAINBOW = ENTITY_TYPES.register("hollow_rainbow",
            () -> EntityType.Builder.<HollowRainbowEntity>of(HollowRainbowEntity::new, MobCategory.MISC)
                    .sized(1.35F, 1.35F)
                    .clientTrackingRange(128)
                    .updateInterval(1)
                    .fireImmune()
                    .build("hollow_rainbow"));

    public static final RegistryObject<EntityType<RedTechniqueEntity>> RED_TECHNIQUE = ENTITY_TYPES.register("technique_red_orb",
            () -> EntityType.Builder.<RedTechniqueEntity>of(RedTechniqueEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(128)
                    .updateInterval(1)
                    .fireImmune()
                    .build("technique_red_orb"));

    public static final RegistryObject<EntityType<BlueTechniqueEntity>> BLUE_TECHNIQUE = ENTITY_TYPES.register("technique_blue_orb",
            () -> EntityType.Builder.<BlueTechniqueEntity>of(BlueTechniqueEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(128)
                    .updateInterval(1)
                    .fireImmune()
                    .build("technique_blue_orb"));

    public static final RegistryObject<EntityType<YellowTechniqueEntity>> YELLOW_TECHNIQUE = ENTITY_TYPES.register("technique_yellow_orb",
            () -> EntityType.Builder.<YellowTechniqueEntity>of(YellowTechniqueEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(128)
                    .updateInterval(1)
                    .fireImmune()
                    .build("technique_yellow_orb"));

    public static final RegistryObject<EntityType<GreenTechniqueEntity>> GREEN_TECHNIQUE = ENTITY_TYPES.register("technique_green_orb",
            () -> EntityType.Builder.<GreenTechniqueEntity>of(GreenTechniqueEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(128)
                    .updateInterval(1)
                    .fireImmune()
                    .build("technique_green_orb"));

    public static final RegistryObject<EntityType<OrangeTechniqueEntity>> ORANGE_TECHNIQUE = ENTITY_TYPES.register("technique_orange_orb",
            () -> EntityType.Builder.<OrangeTechniqueEntity>of(OrangeTechniqueEntity::new, MobCategory.MISC)
                    .sized(0.8F, 0.8F)
                    .clientTrackingRange(128)
                    .updateInterval(1)
                    .fireImmune()
                    .build("technique_orange_orb"));

    private ModEntities() {
    }

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(GOJO_500M.get(), Gojo500MEntity.createAttributes().build());
    }
}
