package dev.dov.hack.echo.client.utils.items;

import dev.dov.hack.echo.client.runtime.api.ItemStackView;
import dev.dov.hack.echo.client.utils.inventory.SlotAction;
import dev.dov.hack.echo.client.utils.inventory.SlotPackets;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;

public class PlayerInventoryView {
    private final Inventory inventory;

    
    public PlayerInventoryView(Inventory inventory) {
        this.inventory = inventory;
    }

    
    public ItemStackView getStack(int slot) {
        return new ItemStackView(inventory.getItem(slot));
    }

    
    public int size() {
        return inventory.getContainerSize();
    }

    
    public int getSelectedSlot() {
        return inventory.getSelectedSlot();
    }

    
    public ItemStackView getSelectedStack() {
        return new ItemStackView(inventory.getItem(inventory.getSelectedSlot()));
    }

    
    public void swap(int inventorySlot, int button) {
        Minecraft client = Minecraft.getInstance();
        if (client.gameMode == null || client.player == null) {
            return;
        }
        InventoryMenu screenHandler = client.player.inventoryMenu;
        SlotPackets.clickSlot(
                screenHandler.containerId, toScreenSlot(inventorySlot), button, SlotAction.SWAP, client.player);
    }

    
    private int toScreenSlot(int slot) {
        if (slot <= 8) {
            return 36 + slot;
        }
        if (slot <= 35) {
            return slot;
        }
        if (slot <= 39) {
            return 44 - slot;
        }
        return 45;
    }
}
