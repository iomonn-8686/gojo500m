package com.gojo500m.client;

import com.gojo500m.entity.Gojo500MEntity;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

public class Gojo500MModel extends PlayerModel<Gojo500MEntity> {
    public Gojo500MModel(ModelPart root, boolean slim) {
        super(root, slim);
        this.setAllVisible(true);
    }

    @Override
    public void setupAnim(Gojo500MEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        this.head.xRot = 0.0F;
        this.head.yRot = 0.0F;
        this.head.zRot = 0.0F;
        this.body.xRot = 0.0F;
        this.body.yRot = 0.0F;
        this.body.zRot = 0.0F;
        this.rightArm.xRot = 0.0F;
        this.rightArm.yRot = 0.0F;
        this.rightArm.zRot = 0.0F;
        this.leftArm.xRot = 0.0F;
        this.leftArm.yRot = 0.0F;
        this.leftArm.zRot = 0.0F;
        this.rightLeg.xRot = 0.0F;
        this.rightLeg.yRot = 0.0F;
        this.rightLeg.zRot = 0.0F;
        this.leftLeg.xRot = 0.0F;
        this.leftLeg.yRot = 0.0F;
        this.leftLeg.zRot = 0.0F;
        this.head.yRot = (float) Math.toRadians(netHeadYaw);
        this.head.xRot = (float) Math.toRadians(headPitch);

        double horizontalSpeed = Math.sqrt(entity.getDeltaMovement().x * entity.getDeltaMovement().x
                + entity.getDeltaMovement().z * entity.getDeltaMovement().z);
        int state = entity.getAnimState();
        switch (state) {
            case 0 -> applyIdle(entity, ageInTicks, horizontalSpeed);
            case 1 -> {
                this.rightArm.xRot = rad(-90.0F);
                this.rightArm.yRot = rad(-22.5F);
            }
            case 2 -> {
                this.body.xRot = rad(19.0F);
                this.body.yRot = rad(-24.0F);
                this.rightArm.xRot = rad(-70.0F);
                this.rightArm.zRot = rad(-18.0F);
            }
            case 3 -> {
                this.rightArm.xRot = rad(-70.0F);
                this.rightArm.yRot = rad(-35.0F);
                this.leftArm.xRot = rad(-70.0F);
                this.leftArm.yRot = rad(35.0F);
            }
            case 4 -> applyPunch(ageInTicks);
            case 5 -> {
                this.body.xRot = rad(39.0F);
                this.body.yRot = rad(-38.0F);
                this.body.zRot = rad(-27.0F);
                this.rightArm.xRot = rad(-113.0F);
                this.rightArm.yRot = rad(25.0F);
                this.rightArm.zRot = rad(12.0F);
                this.rightLeg.xRot = rad(-53.0F);
                this.rightLeg.yRot = rad(25.0F);
                this.rightLeg.zRot = rad(12.0F);
            }
            case 6 -> {
                this.body.xRot = rad(-4.0F);
                this.body.yRot = rad(77.0F);
                this.body.zRot = rad(4.0F);
                this.leftLeg.xRot = rad(-129.0F);
                this.leftLeg.yRot = rad(-6.0F);
                this.leftLeg.zRot = rad(-61.0F);
            }
            case 7 -> {
                this.body.xRot = rad(-35.0F);
                this.body.yRot = rad(-35.0F);
                this.body.zRot = rad(48.0F);
                this.rightLeg.xRot = rad(-38.0F);
                this.rightLeg.yRot = rad(78.0F);
                this.rightLeg.zRot = rad(57.0F);
            }
            case 8 -> applyRotatingKick(ageInTicks);
            case 9 -> applyStep(entity, ageInTicks);
            case 10 -> applyFrontStep(ageInTicks);
            case 11 -> applyBackSomersault(ageInTicks);
            case 12 -> applyGuard();
            default -> applyIdle(entity, ageInTicks, horizontalSpeed);
        }
    }

    private void applyIdle(Gojo500MEntity entity, float ageInTicks, double speed) {
        if (speed > 0.35D) {
            this.body.xRot = rad(30.0F);
            this.rightArm.xRot = rad(-4.0F);
            this.leftArm.xRot = rad(-4.0F);
            this.rightArm.zRot = rad(16.0F);
            this.leftArm.zRot = rad(-16.0F);
            this.rightLeg.xRot = rad(19.0F);
            this.leftLeg.xRot = rad(19.0F);
            this.rightLeg.yRot = rad(-17.0F);
            this.leftLeg.yRot = rad(17.0F);
        }
    }

    private void applyPunch(float ageInTicks) {
        boolean right = ((int) ageInTicks / 4) % 2 == 0;
        this.body.yRot = rad(right ? -45.0F : 45.0F);
        if (right) {
            this.rightArm.xRot = rad(-90.0F);
            this.rightArm.yRot = rad(22.5F);
            this.leftArm.xRot = rad(-45.0F);
        } else {
            this.leftArm.xRot = rad(-90.0F);
            this.leftArm.yRot = rad(-22.5F);
            this.rightArm.xRot = rad(-45.0F);
        }
    }

    private void applyRotatingKick(float ageInTicks) {
        float phase = (ageInTicks % 20.0F) / 20.0F;
        if (phase < 0.5F) {
            this.body.zRot = rad(180.0F);
            this.rightLeg.xRot = rad(90.0F);
            this.leftLeg.xRot = rad(-90.0F);
        } else {
            this.body.xRot = rad(720.0F * phase);
        }
    }

    private void applyStep(Gojo500MEntity entity, float ageInTicks) {
        boolean right = entity.tickCount % 2 == 0;
        this.body.xRot = rad(45.0F);
        if (right) {
            this.rightArm.xRot = rad(-70.0F);
            this.rightArm.yRot = rad(49.0F);
            this.rightArm.zRot = rad(21.0F);
            this.leftArm.zRot = rad(-94.0F);
        } else {
            this.leftArm.xRot = rad(-70.0F);
            this.leftArm.yRot = rad(-49.0F);
            this.leftArm.zRot = rad(-21.0F);
            this.rightArm.zRot = rad(94.0F);
        }
    }

    private void applyFrontStep(float ageInTicks) {
        float spin = (ageInTicks % 20.0F) / 20.0F;
        this.body.yRot = rad(360.0F * spin);
        this.body.xRot = rad(45.0F);
        this.rightLeg.xRot = rad(-45.0F);
        this.leftLeg.xRot = rad(20.0F);
    }

    private void applyBackSomersault(float ageInTicks) {
        float phase = (ageInTicks % 20.0F) / 20.0F;
        this.body.xRot = rad(360.0F * phase);
        this.rightLeg.xRot = rad(60.0F);
        this.leftLeg.xRot = rad(60.0F);
    }

    private void applyGuard() {
        this.rightArm.xRot = rad(-62.0F);
        this.rightArm.yRot = rad(-57.0F);
        this.rightArm.zRot = rad(-57.0F);
        this.leftArm.xRot = rad(-62.0F);
        this.leftArm.yRot = rad(57.0F);
        this.leftArm.zRot = rad(57.0F);
    }

    private static float rad(float degrees) {
        return (float) Math.toRadians(degrees);
    }
}
