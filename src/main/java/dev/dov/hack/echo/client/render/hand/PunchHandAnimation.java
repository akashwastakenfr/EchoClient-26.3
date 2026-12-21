package dev.dov.hack.echo.client.render.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

public class PunchHandAnimation extends HandAnimation {
    public PunchHandAnimation() {
        super("Punch");
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        HandPoseTransform.translate(matrices, arm, 0.0F);
        float angle = swingProgress <= 0.0F ? 0.0F : -Mth.sin(swingProgress * 13.0F) * 37.0F;
        matrices.rotate(Axis.XP.rotationDegrees(angle));
    }
}
