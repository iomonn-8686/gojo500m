package com.gojo500m.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

public final class OrbSphereRenderer {
    private static final int LATITUDE_SEGMENTS = 12;
    private static final int LONGITUDE_SEGMENTS = 20;

    private OrbSphereRenderer() {
    }

    public static void render(PoseStack poseStack, MultiBufferSource buffer, float radius,
                              float red, float green, float blue, float alpha, float rotation) {
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation));
        PoseStack.Pose pose = poseStack.last();
        VertexConsumer vertices = buffer.getBuffer(RenderType.lightning());

        for (int latitude = 0; latitude < LATITUDE_SEGMENTS; latitude++) {
            double lat0 = -Math.PI / 2.0D + Math.PI * latitude / LATITUDE_SEGMENTS;
            double lat1 = -Math.PI / 2.0D + Math.PI * (latitude + 1) / LATITUDE_SEGMENTS;
            for (int longitude = 0; longitude < LONGITUDE_SEGMENTS; longitude++) {
                double lon0 = Math.PI * 2.0D * longitude / LONGITUDE_SEGMENTS;
                double lon1 = Math.PI * 2.0D * (longitude + 1) / LONGITUDE_SEGMENTS;
                float shade = sphereShade(lat0, lat1, lon0, lon1);

                vertex(vertices, pose, radius, lat0, lon0, red, green, blue, alpha, shade);
                vertex(vertices, pose, radius, lat0, lon1, red, green, blue, alpha, shade);
                vertex(vertices, pose, radius, lat1, lon1, red, green, blue, alpha, shade);
                vertex(vertices, pose, radius, lat1, lon0, red, green, blue, alpha, shade);
            }
        }
        poseStack.popPose();
    }

    private static float sphereShade(double lat0, double lat1, double lon0, double lon1) {
        double latitude = (lat0 + lat1) * 0.5D;
        double longitude = (lon0 + lon1) * 0.5D;
        double nx = Math.cos(latitude) * Math.cos(longitude);
        double ny = Math.sin(latitude);
        double nz = Math.cos(latitude) * Math.sin(longitude);
        return (float) (0.32D + 0.68D * Math.max(0.0D, nx * -0.45D + ny * 0.65D + nz * 0.62D));
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, float radius,
                               double latitude, double longitude, float red, float green, float blue,
                               float alpha, float shade) {
        float x = radius * (float) (Math.cos(latitude) * Math.cos(longitude));
        float y = radius * (float) Math.sin(latitude);
        float z = radius * (float) (Math.cos(latitude) * Math.sin(longitude));
        vertices.vertex(pose.pose(), x, y, z)
                .color(Math.min(1.0F, red * shade + 0.12F),
                        Math.min(1.0F, green * shade + 0.12F),
                        Math.min(1.0F, blue * shade + 0.12F), alpha)
                .endVertex();
    }
}
