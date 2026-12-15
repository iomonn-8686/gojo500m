package com.gojo500m.client;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.Gojo500MEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class Gojo500MRenderer extends HumanoidMobRenderer<Gojo500MEntity, PlayerModel<Gojo500MEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Gojo500MMod.MODID, "textures/entity/gojo_500m.png");

    public Gojo500MRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(Gojo500MEntity entity) {
        return TEXTURE;
    }
}
