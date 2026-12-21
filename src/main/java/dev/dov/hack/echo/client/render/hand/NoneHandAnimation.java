package dev.dov.hack.echo.client.render.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;

public class NoneHandAnimation extends HandAnimation {
    public NoneHandAnimation() {
        super("None");
    }

    @Override
    public void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm) {
        return;
    }
}
