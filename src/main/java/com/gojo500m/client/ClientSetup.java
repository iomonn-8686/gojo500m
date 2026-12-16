package com.gojo500m.client;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Gojo500MMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GOJO_500M.get(), Gojo500MRenderer::new);
        event.registerEntityRenderer(ModEntities.HOLLOW_RAINBOW.get(), HollowRainbowRenderer::new);
        event.registerEntityRenderer(ModEntities.TECHNIQUE_ORB.get(), TechniqueOrbRenderer::new);
    }
}
