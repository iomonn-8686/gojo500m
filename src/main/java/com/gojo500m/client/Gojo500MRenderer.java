package com.gojo500m.client;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.Gojo500MEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;

public class Gojo500MRenderer extends HumanoidMobRenderer<Gojo500MEntity, PlayerModel<Gojo500MEntity>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Gojo500MMod.MODID, "textures/entity/gojo_500m.png");

    public Gojo500MRenderer(EntityRendererProvider.Context context) {
        super(context, createModel(context), 0.5F);
        this.addLayer(new HumanoidArmorLayer<>(this,
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
                context.getModelManager()));
    }

    private static PlayerModel<Gojo500MEntity> createModel(EntityRendererProvider.Context context) {
        PlayerModel<Gojo500MEntity> model =
                new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false);
        model.setAllVisible(true);
        return model;
    }

    @Override
    public ResourceLocation getTextureLocation(Gojo500MEntity entity) {
        return TEXTURE;
    }
}
