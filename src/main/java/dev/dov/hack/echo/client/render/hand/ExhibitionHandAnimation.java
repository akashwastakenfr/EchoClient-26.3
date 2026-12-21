package dev.dov.hack.echo.client.render.hand;

import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

public class ExhibitionHandAnimation extends HandAnimation {
    public ExhibitionHandAnimation() {
        super("Exhibition");
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        if (arm != Minecraft.getInstance().player.getMainArm()) {
            applyConfiguredSwing(matrices, arm, swingProgress);
            return;
        }
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        matrices.translate(side * -0.1F, 0.2F, 0.0F);
        float wave = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
        matrices.rotate(Axis.ZP.rotationDegrees(side * wave * 10.0F));
        matrices.rotate(Axis.XP.rotationDegrees(wave * -35.0F));
        matrices.rotate(Axis.XP.rotationDegrees(-102.25F));
        matrices.rotate((arm == HumanoidArm.RIGHT ? Axis.YP : Axis.YN).rotationDegrees(13.365F));
        matrices.rotate((arm == HumanoidArm.RIGHT ? Axis.ZP : Axis.ZN).rotationDegrees(78.05F));
    }
}
