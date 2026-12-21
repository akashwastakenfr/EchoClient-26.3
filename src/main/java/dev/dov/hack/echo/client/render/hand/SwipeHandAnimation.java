package dev.dov.hack.echo.client.render.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

public class SwipeHandAnimation extends HandAnimation {
    public SwipeHandAnimation() {
        super("Swipe");
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        HandPoseTransform.translate(matrices, arm, 0.0F);
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float wave = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
        matrices.rotate(Axis.ZP.rotationDegrees(side * wave * -20.0F));
    }
}
