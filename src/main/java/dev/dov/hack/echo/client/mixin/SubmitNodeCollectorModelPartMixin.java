package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.gfx.HandChamsRenderer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(OrderedSubmitNodeCollector.class)
public interface SubmitNodeCollectorModelPartMixin {
    @ModifyVariable(method = "submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/UvMapping;II)V", at = @At("HEAD"), ordinal = 3, argsOnly = true)
    default int echo$modifySubmitModelPartOutline(int outlineColor) {
        return HandChamsRenderer.overrideOutlineColor(outlineColor);
    }
}
