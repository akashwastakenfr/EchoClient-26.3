package dev.dov.hack.echo.client.gfx;

import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;

public final class MatrixStackTransforms {
    private static final String UTILITY_CLASS_MESSAGE =
            "This is a utility class and cannot be instantiated";

    private MatrixStackTransforms() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MESSAGE);
    }

    
    public static void rotate(PoseStack matrices, Quaternionf rotation) {
        matrices.rotate(rotation);
    }
}
