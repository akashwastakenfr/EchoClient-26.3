package dev.dov.hack.echo.client.render.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

public class StabHandAnimation extends HandAnimation {
    public StabHandAnimation() {
        super("Stab");
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        float wave = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
        HandPoseTransform.translate(matrices, arm, 0.0F);
        matrices.translate(0.0F, 0.0F, -wave / 4.0F);
        matrices.rotate(Axis.XP.rotationDegrees(-120.0F));
    }
}
