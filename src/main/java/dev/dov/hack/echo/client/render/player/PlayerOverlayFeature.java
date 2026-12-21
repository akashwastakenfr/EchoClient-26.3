package dev.dov.hack.echo.client.render.player;

import dev.dov.hack.echo.client.modules.impl.render.ChinaHat;
import dev.dov.hack.echo.client.modules.impl.render.Freecam;
import dev.dov.hack.echo.client.gfx.MatrixStackTransforms;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import org.joml.Matrix4f;

public class PlayerOverlayFeature extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final float MAX_MODEL_SCALE_SQUARED = 16.0f;
    private static final float HEAD_ROTATION_DEGREES = 180.0f;
    private static final float HEAD_OFFSET = 0.42f;

    public PlayerOverlayFeature(RenderLayerParent<AvatarRenderState, PlayerModel> context) {
        super(context);
    }

    @Override
    public void render(PoseStack matrices, SubmitNodeCollector commands, int light, AvatarRenderState state, float limbAngle, float limbDistance) {
        boolean bypass = Freecam.isPerspectiveRefreshBypassed();
        ChinaHat chinaHat = ChinaHat.instance;
        if (!bypass && chinaHat == null) {
            return;
        }
        if (!chinaHat.isEnabled()) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || state.id != client.player.getId()) {
            return;
        }

        Matrix4f matrix = matrices.last().pose();
        float scaleSquared = matrix.m00() * matrix.m00()
                + matrix.m01() * matrix.m01() + matrix.m02() * matrix.m02();
        if (!bypass) {
            if (scaleSquared > MAX_MODEL_SCALE_SQUARED) {
                return;
            }
            matrices.pushPose();
        }

        PlayerModel model = getParentModel();
        model.root().translateAndRotate(matrices);
        model.head.translateAndRotate(matrices);
        MatrixStackTransforms.rotate(matrices, Axis.ZP.rotationDegrees(HEAD_ROTATION_DEGREES));
        matrices.translate(0.0f, HEAD_OFFSET, 0.0f);
        chinaHat.render(matrices.last().pose());
        matrices.popPose();
    }
}
