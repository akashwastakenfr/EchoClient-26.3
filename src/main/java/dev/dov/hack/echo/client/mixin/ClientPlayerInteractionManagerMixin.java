package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.EchoClient;
import dev.dov.hack.echo.client.event.interaction.BlockInteractEvent;
import dev.dov.hack.echo.client.event.interaction.EntityAttackEvent;
import dev.dov.hack.echo.client.event.interaction.HandInteractEvent;
import dev.dov.hack.echo.client.event.movement.RotationContext;
import dev.dov.hack.echo.client.event.movement.RotationEvent;
import dev.dov.hack.echo.client.modules.impl.internals.Prevent;
import dev.dov.hack.echo.client.modules.impl.world.NoBreakDelay;
import dev.dov.hack.echo.client.utils.inventory.InventoryActionScheduler;
import dev.dov.hack.echo.client.utils.inventory.SlotAction;
import dev.dov.hack.echo.client.utils.inventory.SlotPackets;
import dev.dov.hack.echo.client.utils.targeting.TargetSelection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MultiPlayerGameMode.class)
public abstract class ClientPlayerInteractionManagerMixin {
    @Inject(method = {"clickSlot", "clickSlot"}, at = @At("HEAD"), cancellable = true, require = 0)
    private void protectOffhandTotem(int syncId, int slotId, int button, ContainerInput action, Player player, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.level == null || EchoClient.ModuleManager == null) {
            return;
        }
        Prevent prevent = (Prevent) EchoClient.ModuleManager.findFeature(Prevent.class);
        if (prevent != null && prevent.isEnabled() && Prevent.untotem.getValue()
                && Prevent.inInventory.getValue() && !InventoryActionScheduler.isTransferring()) {
            boolean hasTotem = client.player.getOffhandItem().getItem() == Items.TOTEM_OF_UNDYING;
            SlotAction slotAction = SlotPackets.fromEnum(action);
            if (slotId == 45 && hasTotem) {
                callback.cancel();
            } else if (slotAction == SlotAction.SWAP && button == 40 && hasTotem) {
                callback.cancel();
            }
        }
    }

    @Inject(method = "interactItem", at = @At("HEAD"), cancellable = true)
    private void beforeItemInteraction(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> callback) {
        if (EchoClient.ModuleManager != null && !EchoClient.eventsDisabled) {
            HandInteractEvent.Pre event = new HandInteractEvent.Pre(player, hand);
            event.post();
            if (event.cancelled) {
                callback.setReturnValue(InteractionResult.PASS);
            }
        }
    }

    @ModifyArg(method = "interactItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;sendSequencedPacket(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/multiplayer/prediction/PredictiveAction;)V"), index = 1)
    private PredictiveAction rotateItemInteractionPacket(PredictiveAction original) {
        return sequence -> {
            var packet = original.predict(sequence);
            if (packet instanceof ServerboundUseItemPacket interaction) {
                RotationEvent rotation = RotationEvent.dispatch(RotationContext.INTERACT, interaction.yRot(), interaction.xRot());
                return new ServerboundUseItemPacket(interaction.hand(), sequence, rotation.getYaw(), rotation.getPitch());
            }
            return packet;
        };
    }

    @Inject(method = "interactBlockInternal", at = @At("HEAD"), cancellable = true)
    private void beforeBlockInteraction(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        if (EchoClient.ModuleManager != null && !EchoClient.eventsDisabled) {
            BlockInteractEvent.Pre event = new BlockInteractEvent.Pre(player, hand, hit);
            event.post();
            if (event.cancelled) {
                callback.setReturnValue(InteractionResult.PASS);
            }
        }
    }

    @Inject(method = "interactBlockInternal", at = @At("RETURN"))
    private void afterBlockInteraction(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        if (EchoClient.ModuleManager != null && !EchoClient.eventsDisabled) {
            new BlockInteractEvent.Post(player, hand, hit).post();
        }
    }

    @Inject(method = "attackEntity", at = @At("HEAD"), cancellable = true)
    private void beforeEntityAttack(Player player, Entity target, CallbackInfo callback) {
        if (!EchoClient.eventsDisabled && EchoClient.ModuleManager != null) {
            EntityAttackEvent.Pre event = new EntityAttackEvent.Pre(player, target);
            event.post();
            if (event.cancelled) {
                callback.cancel();
            }
        }
    }

    @Inject(method = "attackEntity", at = @At("TAIL"))
    private void afterEntityAttack(Player player, Entity target, CallbackInfo callback) {
        if (EchoClient.eventsDisabled) {
            return;
        }
        TargetSelection.recordAttack(target);
        if (EchoClient.ModuleManager != null) {
            new EntityAttackEvent.Post(player, target).post();
        }
    }

    @ModifyConstant(method = "updateBlockBreakingProgress", constant = @Constant(intValue = 5))
    public int removeBlockBreakingDelay(int original) {
        if (EchoClient.eventsDisabled) {
            return original;
        }
        if (EchoClient.ModuleManager == null) {
            return original;
        }
        return ((NoBreakDelay) EchoClient.ModuleManager.findFeature(NoBreakDelay.class)).isEnabled() ? 0 : original;
    }
}
