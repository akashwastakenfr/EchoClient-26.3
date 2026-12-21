package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.modules.impl.render.ViewModel;
import dev.dov.hack.echo.client.gfx.HandChamsRenderer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import net.minecraft.util.Mth;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
    private void beginHandChams(float tickProgress, PoseStack matrices, SubmitNodeCollector queue, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, CallbackInfo callback) {
        HandChamsRenderer.beginCapture();
    }

    @Inject(method = "submitHandsWithItems", at = @At("RETURN"))
    private void finishHandChams(float tickProgress, PoseStack matrices, SubmitNodeCollector queue, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, CallbackInfo callback) {
        HandChamsRenderer.endCapture();
        HandChamsRenderer.flushCapturedOutlines();
    }

    @Inject(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER))
    private void applyViewModelTransform(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, float tickProgress, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack matrices, SubmitNodeCollector queue, int light, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        if (EchoClient.ModuleManager == null) {
            return;
        }
        ViewModel viewModel = (ViewModel) EchoClient.ModuleManager.findFeature(ViewModel.class);
        if (viewModel == null || !viewModel.isEnabled()) {
            return;
        }
        float x = hand == InteractionHand.MAIN_HAND ? ViewModel.posXMain.getValue() : ViewModel.posXOff.getValue();
        float y = hand == InteractionHand.MAIN_HAND ? ViewModel.posYMain.getValue() : ViewModel.posYOff.getValue();
        float z = hand == InteractionHand.MAIN_HAND ? ViewModel.posZMain.getValue() : ViewModel.posZOff.getValue();
        float rotationX = hand == InteractionHand.MAIN_HAND ? ViewModel.rotXMain.getValue() : ViewModel.rotXOff.getValue();
        float rotationY = hand == InteractionHand.MAIN_HAND ? ViewModel.rotYMain.getValue() : ViewModel.rotYOff.getValue();
        float rotationZ = hand == InteractionHand.MAIN_HAND ? ViewModel.rotZMain.getValue() : ViewModel.rotZOff.getValue();
        float scale = hand == InteractionHand.MAIN_HAND ? ViewModel.scaleMain.getValue() : ViewModel.scaleOff.getValue();
        matrices.translate(x, y, z);
        matrices.rotate(Axis.XP.rotationDegrees(rotationX));
        matrices.rotate(Axis.YP.rotationDegrees(rotationY));
        matrices.rotate(Axis.ZP.rotationDegrees(rotationZ));
        matrices.scale(scale, scale, scale);
    }

    @Inject(method = "swingArm(FLcom/mojang/blaze3d/vertex/PoseStack;ILnet/minecraft/world/entity/HumanoidArm;)V", at = @At("HEAD"), cancellable = true)
    private void replaceSwingAnimation(float swingProgress, PoseStack matrices, int armSign, HumanoidArm arm, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        if (EchoClient.ModuleManager != null) {
            ViewModel viewModel = (ViewModel) EchoClient.ModuleManager.findFeature(ViewModel.class);
            if (viewModel != null && viewModel.isEnabled()) {
                callback.cancel();
                viewModel.getSelectedAnimation().apply(swingProgress, matrices, armSign, arm);
            }
        }
    }

    @Inject(method = "applyEatTransform(Lcom/mojang/blaze3d/vertex/PoseStack;FLnet/minecraft/world/entity/HumanoidArm;FI)V", at = @At("HEAD"), cancellable = true)
    private void modifyEatingAnimation(PoseStack matrices, float tickProgress, HumanoidArm arm, float useItemRemainingTicks, int useDuration, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        if (EchoClient.ModuleManager == null) {
            return;
        }
        ViewModel viewModel = (ViewModel) EchoClient.ModuleManager.findFeature(ViewModel.class);
        if (viewModel == null || !viewModel.isEnabled()) {
            return;
        }
        if (!ViewModel.eatingAnimation.getValue()) {
            callback.cancel();
            return;
        }
        float strength = Mth.clamp(ViewModel.eatingBob.getValue(), 0.0F, 2.0F);
        if (!Mth.equal(strength, 1.0F)) {
            callback.cancel();
            float remainingTicks = useItemRemainingTicks - tickProgress + 1.0F;
            float useFraction = useDuration <= 0 ? 1.0F : remainingTicks / useDuration;
            if (useFraction < 0.8F) {
                float bob = Mth.abs(Mth.cos(remainingTicks / 4.0F * (float) Math.PI) * 0.1F) * strength;
                matrices.translate(0.0F, bob, 0.0F);
            }
            float progress = (1.0F - (float) Math.pow(useFraction, 27.0)) * strength;
            int armSign = arm == HumanoidArm.RIGHT ? 1 : -1;
            matrices.translate(progress * 0.6F * armSign, progress * -0.5F, 0.0F);
            matrices.rotate(Axis.YP.rotationDegrees(armSign * progress * 90.0F));
            matrices.rotate(Axis.XP.rotationDegrees(progress * 10.0F));
            matrices.rotate(Axis.ZP.rotationDegrees(armSign * progress * 30.0F));
        }
    }
}
