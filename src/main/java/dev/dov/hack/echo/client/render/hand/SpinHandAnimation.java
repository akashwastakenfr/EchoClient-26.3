package dev.dov.hack.echo.client.render.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import com.mojang.math.Axis;

public class SpinHandAnimation extends HandAnimation {
    public SpinHandAnimation() {
        super("Spin");
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        HandPoseTransform.translate(matrices, arm, 0.0F);
        matrices.rotate(Axis.XP.rotationDegrees(swingProgress * -360.0F));
    }
}
