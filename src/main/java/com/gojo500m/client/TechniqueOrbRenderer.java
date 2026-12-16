package com.gojo500m.client;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.TechniqueOrbEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class TechniqueOrbRenderer extends EntityRenderer<TechniqueOrbEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Gojo500MMod.MODID, "textures/entity/gojo_500m.png");

    public TechniqueOrbRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(TechniqueOrbEntity entity, float yaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        float pulse = 0.9F + 0.1F * (float) Math.sin((entity.tickCount + partialTicks) * 0.22F);
        int rgb = entity.getTechnique().rgb();
        float red = (rgb >> 16 & 255) / 255.0F;
        float green = (rgb >> 8 & 255) / 255.0F;
        float blue = (rgb & 255) / 255.0F;
        OrbSphereRenderer.render(poseStack, buffer, 0.65F * pulse, red, green, blue, 0.98F,
                (entity.tickCount + partialTicks) * 2.4F);
        OrbSphereRenderer.render(poseStack, buffer, 0.76F * pulse, red, green, blue, 0.2F,
                -(entity.tickCount + partialTicks) * 1.6F);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(TechniqueOrbEntity entity) {
        return TEXTURE;
    }
}
