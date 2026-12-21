package dev.dov.hack.echo.client.render.hand;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

public class CustomHandAnimation extends HandAnimation {
    public CustomHandAnimation() {
        super("Custom");
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        applyConfiguredSwing(matrices, arm, swingProgress);
        float wave = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
        if (arm != Minecraft.getInstance().player.getMainArm()) {
            applyConfiguredSwing(matrices, arm, swingProgress);
            return;
        }
        matrices.rotate(Axis.XP.rotationDegrees(70.0F));
        matrices.rotate(Axis.YP.rotationDegrees(-30.0F * (1.0F - wave) - 30.0F));
        matrices.rotate(Axis.ZP.rotationDegrees(110.0F));
    }
}
