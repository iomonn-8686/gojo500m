package com.gojo500m.client;

import com.gojo500m.Gojo500MMod;
import com.gojo500m.entity.HollowRainbowEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class HollowRainbowRenderer extends EntityRenderer<HollowRainbowEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(Gojo500MMod.MODID, "textures/entity/gojo_500m.png");
    private final net.minecraft.client.renderer.entity.ItemRenderer itemRenderer;
    private final ItemStack stack = new ItemStack(Items.NETHER_STAR);

    public HollowRainbowRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(HollowRainbowEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.mulPose(this.entityRenderDispatcher.cameraOrientation());
        poseStack.mulPose(Axis.ZP.rotationDegrees((entity.tickCount + partialTicks) * 28.0F));
        float scale = 2.4F;
        poseStack.scale(scale, scale, scale);
        this.itemRenderer.renderStatic(this.stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(HollowRainbowEntity entity) {
        return TEXTURE;
    }
}
