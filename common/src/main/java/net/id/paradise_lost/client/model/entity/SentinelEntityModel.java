package net.id.paradise_lost.client.model.entity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Monster;

public class SentinelEntityModel<T extends Monster> extends HumanoidModel<T> {
    public SentinelEntityModel(ModelPart modelPart) {
        super(modelPart);
    }

    public void setupAnim(T livingEntity, float f, float g, float h, float i, float j) {
        boolean bl = livingEntity.getFallFlyingTicks() > 4;
        boolean bl2 = livingEntity.isVisuallySwimming();
        head.yRot = i * (float) (Math.PI / 180.0);
        if (bl) {
            head.xRot = (float) (-Math.PI / 4);
        } else if (swimAmount > 0.0F) {
            if (bl2) {
                head.xRot = rotlerpRad(swimAmount, head.xRot, (float) (-Math.PI / 4));
            } else {
                head.xRot = rotlerpRad(swimAmount, head.xRot, j * (float) (Math.PI / 180.0));
            }
        } else {
            head.xRot = j * (float) (Math.PI / 180.0);
        }

        body.yRot = 0.0F;
        rightArm.z = 0.0F;
        rightArm.x = -5.0F;
        leftArm.z = 0.0F;
        leftArm.x = 5.0F;
        float k = 1.0F;
        if (bl) {
            k = (float) livingEntity.getDeltaMovement().lengthSqr();
            k /= 0.2F;
            k *= k * k;
        }

        if (k < 1.0F) {
            k = 1.0F;
        }

        rightArm.xRot = Mth.cos(f * 0.6662F + (float) Math.PI) * 2.0F * g * 0.5F / k;
        leftArm.xRot = Mth.cos(f * 0.6662F) * 2.0F * g * 0.5F / k;
        rightArm.zRot = 0.0F;
        leftArm.zRot = 0.0F;
        rightLeg.xRot = Mth.cos(f * 0.6662F) * 1.4F * g / k;
        leftLeg.xRot = Mth.cos(f * 0.6662F + (float) Math.PI) * 1.4F * g / k;
        rightLeg.yRot = 0.005F;
        leftLeg.yRot = -0.005F;
        rightLeg.zRot = 0.005F;
        leftLeg.zRot = -0.005F;
        if (riding) {
            rightArm.xRot += (float) (-Math.PI / 5);
            leftArm.xRot += (float) (-Math.PI / 5);
            rightLeg.xRot = -1.4137167F;
            rightLeg.yRot = (float) (Math.PI / 10);
            rightLeg.zRot = 0.07853982F;
            leftLeg.xRot = -1.4137167F;
            leftLeg.yRot = (float) (-Math.PI / 10);
            leftLeg.zRot = -0.07853982F;
        }

        rightArm.yRot = 0.0F;
        leftArm.yRot = 0.0F;

        setupAttackAnimation(livingEntity, h);

        hat.copyFrom(head);
    }
}
