package dev.dov.hack.echo.client.render.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import com.mojang.math.Axis;

public class Spin360HandAnimation extends HandAnimation {
    private boolean positiveRotation;

    public Spin360HandAnimation() {
        super("Spin360");
        positiveRotation = false;
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        HandPoseTransform.translate(matrices, arm, 0.0F);
        matrices.rotate(Axis.XP.rotationDegrees(swingProgress * (positiveRotation ? 360.0F : -360.0F)));
        if (swingProgress < 0.01F && swingProgress > 0.0F) {
            positiveRotation = !positiveRotation;
        }
    }
}
