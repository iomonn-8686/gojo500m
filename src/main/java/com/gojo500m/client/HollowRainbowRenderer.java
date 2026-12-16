package com.gojo500m.client;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.HollowRainbowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

public class HollowRainbowRenderer extends EntityRenderer<HollowRainbowEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Gojo500MMod.MODID, "textures/entity/gojo_500m.png");
    public HollowRainbowRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(HollowRainbowEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0D, entity.getBbHeight() * 0.5D, 0.0D);
        float age = entity.tickCount + partialTicks;
        int color = entity.getRainbowColor(age);
        float red = (color >> 16 & 255) / 255.0F;
        float green = (color >> 8 & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        float pulse = 0.84F + 0.16F * (float) Math.sin(age * 0.18F);
        OrbSphereRenderer.render(poseStack, buffer, 0.72F * pulse, red, green, blue, 0.96F, age * 3.0F);
        OrbSphereRenderer.render(poseStack, buffer, 0.82F * pulse, red, green, blue, 0.22F, -age * 1.7F);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(HollowRainbowEntity entity) {
        return TEXTURE;
    }
}
