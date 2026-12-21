package dev.dov.hack.echo.client.modules.impl.utility;

import dev.dov.hack.echo.client.event.Subscribe;
import dev.dov.hack.echo.client.event.input.HotbarKeyEvent;
import dev.dov.hack.echo.client.event.input.SelectedSlotEvent;
import dev.dov.hack.echo.client.event.lifecycle.ScreenChangeEvent;
import dev.dov.hack.echo.client.event.network.PacketReceiveEvent;
import dev.dov.hack.echo.client.modules.Module;
import dev.dov.hack.echo.client.handlers.DeferredActionQueue;
import dev.dov.hack.echo.client.settings.BooleanSetting;
import dev.dov.hack.echo.client.settings.IntSetting;
import dev.dov.hack.echo.client.utils.inventory.InventoryScreenSlots;
import dev.dov.hack.echo.client.utils.items.InventoryItems;
import dev.dov.hack.echo.client.utils.targeting.ExplosionDamage;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.world.attribute.EnvironmentAttributes;

public class TotemHand extends Module {
    private static final double CRYSTAL_RANGE = 12.0;
    private static final int ANCHOR_RANGE = 10;
    private static BooleanSetting onPop;
    private static BooleanSetting predictive;
    private static BooleanSetting crystals;
    private static BooleanSetting anchors;
    private static BooleanSetting killable;
    private static IntSetting minDamage;
    private static BooleanSetting swapBackOnSafe;
    private static BooleanSetting onInventoryOpen;
    private static BooleanSetting swapBackOnClose;
    private static IntSetting inventoryChance;
    private int slotBeforeInventory;
    private int inventoryTotemSlot;
    private int predictedTotemSlot;
    private long predictionTick;
    private boolean protectingMainHand;

    public TotemHand() {
        super(new dev.dov.hack.echo.client.modules.ModuleInfo(dev.dov.hack.echo.client.init.CatalogText.literal("Totem Hand"), dev.dov.hack.echo.client.init.CatalogText.literal("Swaps a totem into your main hand on pop, on inventory open, or when explosion damage is predicted"), dev.dov.hack.echo.client.modules.ModuleCategory.UTILITY));
    }

    @Override
    public void postInitialize() {
        slotBeforeInventory = -1;
        inventoryTotemSlot = -1;
        predictedTotemSlot = -1;
        predictionTick = -1L;
        crystals.setVisibilityPredicate(ignored -> predictive.getValue());
        anchors.setVisibilityPredicate(ignored -> predictive.getValue());
        killable.setVisibilityPredicate(ignored -> predictive.getValue());
        minDamage.setVisibilityPredicate(ignored -> predictive.getValue() && !killable.getValue());
        swapBackOnSafe.setVisibilityPredicate(ignored -> predictive.getValue());
        swapBackOnClose.setVisibilityPredicate(ignored -> onInventoryOpen.getValue());
        inventoryChance.setVisibilityPredicate(ignored -> onInventoryOpen.getValue());
        predictive.tooltip("Prediction");
        crystals.tooltip("Prediction");
        anchors.tooltip("Prediction");
        killable.tooltip("Prediction");
        minDamage.tooltip("Prediction");
        swapBackOnSafe.tooltip("Prediction");
    }

    @Override
    public void onEnable() {
        super.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        clearInventoryRestore();
        clearPrediction();
    }

    private int findTotemSlot() {
        return InventoryItems.findStackInHotbar(stack -> stack.getItem() == Items.TOTEM_OF_UNDYING);
    }

    @Subscribe
    private void onPacket(PacketReceiveEvent event) {
        if (isOutsideWorld() || !onPop.getValue()) return;
        if (!(event.getPacket() instanceof ClientboundEntityEventPacket status)) return;
        if (status.getEventId() != 35) return;
        Entity entity = status.getEntity(client.level);
        if (!(entity instanceof Player) || entity != client.player) return;
        int slot = findTotemSlot();
        if (slot != -1) InventoryItems.selectHotbarSlot(slot);
    }

    @Subscribe
    private void onScreenChange(ScreenChangeEvent event) {
        if (isOutsideWorld()) {
            clearInventoryRestore();
            return;
        }
        if (!InventoryScreenSlots.isPlayerInventoryScreen(event.getScreen())) {
            restoreAfterInventory();
            return;
        }
        clearInventoryRestore();
        if (!onInventoryOpen.getValue()) return;
        if (Math.random() * 100.0 >= inventoryChance.getValue()) return;
        int slot = findTotemSlot();
        if (slot == -1) return;
        int current = client.player.getInventory().getSelectedSlot();
        if (swapBackOnClose.getValue() && slot != current) {
            slotBeforeInventory = current;
            inventoryTotemSlot = slot;
        }
        InventoryItems.selectHotbarSlot(slot);
    }

    private void restoreAfterInventory() {
        int previous = slotBeforeInventory;
        int totem = inventoryTotemSlot;
        clearInventoryRestore();
        if (!swapBackOnClose.getValue()) return;
        if (previous < 0 || previous > 8) return;
        if (client.player.getInventory().getSelectedSlot() != totem) return;
        InventoryItems.selectHotbarSlot(previous);
    }

    private void clearInventoryRestore() {
        slotBeforeInventory = -1;
        inventoryTotemSlot = -1;
    }

    private void updatePrediction() {
        if (client.player.tickCount == predictionTick) return;
        predictionTick = client.player.tickCount;
        if (!predictive.getValue() || client.player.isCreative() || client.player.isSpectator()
                || !hasDangerousExplosion()) {
            clearPrediction();
            return;
        }
        boolean holdingTotem = client.player.getMainHandItem().getItem() == Items.TOTEM_OF_UNDYING;
        predictedTotemSlot = holdingTotem ? -1 : findTotemSlot();
        protectingMainHand = holdingTotem || predictedTotemSlot != -1;
    }

    @Subscribe
    private void onSelectedSlot(SelectedSlotEvent event) {
        if (isOutsideWorld() || !protectingMainHand) return;
        int slot = event.getSelectedSlot();
        if (slot < 0 || slot > 8) return;
        if (client.player.getInventory().getItem(slot).getItem() == Items.TOTEM_OF_UNDYING) return;
        event.cancel();
    }

    @Subscribe
    private void onHotbarKey(HotbarKeyEvent event) {
        if (isOutsideWorld()) return;
        updatePrediction();
        if (predictedTotemSlot == -1 || event.slot != predictedTotemSlot) return;
        if (DeferredActionQueue.selectedSlot() == predictedTotemSlot) return;
        if (DeferredActionQueue.ensureSelected(this, predictedTotemSlot, -1, true, null)) {
            event.addClick();
        }
    }

    private boolean hasDangerousExplosion() {
        float threshold = killable.getValue()
                ? client.player.getHealth() + client.player.getAbsorptionAmount() : minDamage.getValue();
        if (crystals.getValue()) {
            for (Entity entity : client.level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(Entity.class), client.player.getBoundingBox().inflate(512.0), e -> true)) {
                if (!(entity instanceof EndCrystal)) continue;
                if (client.player.distanceToSqr(entity) > CRYSTAL_RANGE * CRYSTAL_RANGE) continue;
                if (ExplosionDamage.crystalDamage(client.player, entity.position()) >= threshold) return true;
            }
        }
        if (anchors.getValue()) {
            BlockPos center = client.player.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-ANCHOR_RANGE, -ANCHOR_RANGE, -ANCHOR_RANGE), center.offset(ANCHOR_RANGE, ANCHOR_RANGE, ANCHOR_RANGE))) {
                if (!client.level.getBlockState(pos).is(Blocks.RESPAWN_ANCHOR)) continue;
                if (client.level.getBlockState(pos).getValue(RespawnAnchorBlock.CHARGE) == 0) continue;
                if (((net.minecraft.world.attribute.EnvironmentAttributeReader) client.level.environmentAttributes()).getValue(
                        EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, pos)) continue;
                if (ExplosionDamage.anchorDamage(client.player, pos, null) >= threshold) return true;
            }
        }
        return false;
    }

    public boolean isProtectingMainHand() {
        return isEnabled() && protectingMainHand;
    }

    public boolean isExplosionThreatPresent() {
        if (!isEnabled() || isOutsideWorld() || !predictive.getValue()) return false;
        if (client.player.isCreative() || client.player.isSpectator()) return false;
        return hasDangerousExplosion();
    }

    private void clearPrediction() {
        predictedTotemSlot = -1;
        protectingMainHand = false;
        if (DeferredActionQueue.contains(this)) {
            DeferredActionQueue.finish(this, swapBackOnSafe.getValue());
        }
    }

    
    public static void appendBootstrapSettings(TotemHand Module) {
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.onPop);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.predictive);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.crystals);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.anchors);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.killable);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.minDamage);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.swapBackOnSafe);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.onInventoryOpen);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.swapBackOnClose);
        dev.dov.hack.echo.client.init.CatalogSettings.append(Module, TotemHand.inventoryChance);
    }

    
    public static void assignBootstrapSettings(TotemHand Module, dev.dov.hack.echo.client.settings.BooleanSetting preparedSwapBackOnClose, dev.dov.hack.echo.client.settings.BooleanSetting preparedAnchors, dev.dov.hack.echo.client.settings.IntSetting preparedInventoryChance, dev.dov.hack.echo.client.settings.BooleanSetting preparedPredictive, dev.dov.hack.echo.client.settings.BooleanSetting preparedKillable, dev.dov.hack.echo.client.settings.IntSetting preparedMinDamage, dev.dov.hack.echo.client.settings.BooleanSetting preparedCrystals, dev.dov.hack.echo.client.settings.BooleanSetting preparedOnPop, dev.dov.hack.echo.client.settings.BooleanSetting preparedSwapBackOnSafe, dev.dov.hack.echo.client.settings.BooleanSetting preparedOnInventoryOpen) {
        TotemHand.swapBackOnClose = preparedSwapBackOnClose;
        TotemHand.anchors = preparedAnchors;
        TotemHand.inventoryChance = preparedInventoryChance;
        TotemHand.predictive = preparedPredictive;
        TotemHand.killable = preparedKillable;
        TotemHand.minDamage = preparedMinDamage;
        TotemHand.crystals = preparedCrystals;
        TotemHand.onPop = preparedOnPop;
        TotemHand.swapBackOnSafe = preparedSwapBackOnSafe;
        TotemHand.onInventoryOpen = preparedOnInventoryOpen;
    }
}
