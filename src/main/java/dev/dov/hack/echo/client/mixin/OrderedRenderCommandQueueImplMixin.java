package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.gfx.HandChamsRenderer;
import net.minecraft.client.renderer.SubmitNodeStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(SubmitNodeStorage.class)
public class OrderedRenderCommandQueueImplMixin {
    @ModifyVariable(method = "submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V", at = @At("HEAD"), ordinal = 3, argsOnly = true)
    private int modifySubmitModel(int outlineColor) {
        return HandChamsRenderer.overrideOutlineColor(outlineColor);
    }

    @ModifyVariable(method = "submitItem(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;III[ILnet/minecraft/client/resources/model/geometry/ItemQuads;Lnet/minecraft/client/renderer/item/ItemStackRenderState$FoilType;)V", at = @At("HEAD"), ordinal = 2, argsOnly = true)
    private int modifySubmitItem(int outlineColor) {
        return HandChamsRenderer.overrideOutlineColor(outlineColor);
    }
}
