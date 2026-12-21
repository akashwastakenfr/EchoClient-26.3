package dev.dov.hack.echo.client.render.hand;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.modules.impl.render.ViewModel;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;

public abstract class HandAnimation {
    private final String displayName;

    public HandAnimation(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }

    public abstract void apply(float swingProgress, PoseStack matrices, int direction, HumanoidArm arm);

    
    public static void applyConfiguredSwing(PoseStack matrices, HumanoidArm arm, float swingProgress) {
        ViewModel Module = (ViewModel) EchoClient.ModuleManager.findFeature(ViewModel.class);
        float amplitude = 1.0F;
        if (Module != null && Module.isEnabled()) {
            if (Minecraft.getInstance().player != null) {
                amplitude = arm == Minecraft.getInstance().player.getMainArm()
                        ? ViewModel.strengthMain.getValue()
                        : ViewModel.strengthOff.getValue();
            } else {
                amplitude = ViewModel.strengthMain.getValue();
            }
        }
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        float squaredWave = Mth.sin(swingProgress * swingProgress * (float) Math.PI);
        matrices.rotate(Axis.YP.rotationDegrees(side * (45.0F + squaredWave * -20.0F)));
        float wave = Mth.sin(Mth.sqrt(swingProgress) * (float) Math.PI);
        matrices.rotate(Axis.ZP.rotationDegrees(side * wave * (-2.0F * amplitude)));
        matrices.rotate(Axis.XP.rotationDegrees(wave * (-8.0F * amplitude)));
        matrices.rotate(Axis.YP.rotationDegrees(side * -45.0F));
    }
}
