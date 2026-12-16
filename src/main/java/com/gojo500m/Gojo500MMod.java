package com.gojo500m;

import com.gojo500m.entity.Gojo500MEntity;
import com.gojo500m.entity.ModEntities;
import com.gojo500m.block.ModBlocks;
import com.gojo500m.item.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Gojo500MMod.MODID)
public class Gojo500MMod {
    public static final String MODID = "gojo500m";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Gojo500MMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        ModEntities.ENTITY_TYPES.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        modBus.addListener(this::addCreative);
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("500 Million Years Button Gojo loaded");
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.GOJO_500M_SPAWN_EGG.get());
        }
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModItems.FIVE_HUNDRED_MILLION_BUTTON.get());
        }
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.TECHNIQUE_RED.get());
            event.accept(ModItems.TECHNIQUE_BLUE.get());
            event.accept(ModItems.TECHNIQUE_YELLOW.get());
            event.accept(ModItems.TECHNIQUE_GREEN.get());
            event.accept(ModItems.TECHNIQUE_ORANGE.get());
        }
    }

    @SubscribeEvent
    public void onLivingAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Gojo500MEntity gojo)) {
            return;
        }
        if (event.getSource().is(DamageTypes.GENERIC_KILL) || event.getSource().is(DamageTypes.OUT_OF_WORLD)) {
            return;
        }
        event.setCanceled(true);
        LivingEntity attacker = event.getSource().getEntity() instanceof LivingEntity living ? living : null;
        if (attacker != null && attacker != gojo && !(attacker instanceof Gojo500MEntity)) {
            if (!(attacker instanceof Player player) || (!player.isCreative() && !player.isSpectator())) {
                gojo.setLastHurtByMob(attacker);
                gojo.setTarget(attacker);
            }
        }
        gojo.showBarrier();
    }
}
