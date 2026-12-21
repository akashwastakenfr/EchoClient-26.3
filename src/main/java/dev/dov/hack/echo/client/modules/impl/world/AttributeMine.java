package dev.dov.hack.echo.client.modules.impl.world;

import dev.dov.hack.echo.client.init.CatalogText;
import dev.dov.hack.echo.client.event.Subscribe;
import dev.dov.hack.echo.client.event.input.HandleInputEvent;
import dev.dov.hack.echo.client.modules.ModuleCategory;
import dev.dov.hack.echo.client.modules.Module;
import dev.dov.hack.echo.client.modules.ModuleInfo;
import dev.dov.hack.echo.client.mixin.accessor.ClientPlayerInteractionManagerAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;

public class AttributeMine extends Module {
    private BlockPos lastTarget;
    private int pendingToolSlot;
    private int switchDelay;

    public AttributeMine() {
        super(new ModuleInfo(CatalogText.literal("Attribute Mine"), CatalogText.literal("Technique to mine faster"), ModuleCategory.WORLD));
    }

    @Override
    public void postInitialize() {
        lastTarget = null;
        pendingToolSlot = -1;
        switchDelay = 0;
        super.postInitialize();
    }

    @Subscribe
    private void onHandleInput(HandleInputEvent.Pre event) {
        if (isOutsideWorld()) return;
        if (pendingToolSlot != -1) {
            --switchDelay;
            if (switchDelay <= 0) {
                client.player.getInventory().setSelectedSlot(pendingToolSlot);
                ((ClientPlayerInteractionManagerAccessor) client.gameMode).invokeEnsureHasSentCarriedItem();
                pendingToolSlot = -1;
            }
            return;
        }
        if (!client.options.keyAttack.isDown()) {
            lastTarget = null;
            return;
        }
        if (!(client.hitResult instanceof BlockHitResult hit)) {
            lastTarget = null;
            return;
        }
        BlockPos position = hit.getBlockPos();
        BlockState state = client.level.getBlockState(position);
        if (state.isAir()) {
            lastTarget = null;
            return;
        }
        if (position.equals(lastTarget)) return;
        lastTarget = position;
        int efficiencySlot = findHighestEfficiencySlot();
        int fastestSlot = findFastestToolSlot(state);
        if (efficiencySlot == -1) return;
        Inventory inventory = client.player.getInventory();
        inventory.setSelectedSlot(efficiencySlot);
        ((ClientPlayerInteractionManagerAccessor) client.gameMode).invokeEnsureHasSentCarriedItem();
        if (fastestSlot != -1 && fastestSlot != efficiencySlot) {
            pendingToolSlot = fastestSlot;
            switchDelay = 2;
        }
    }

    private int findHighestEfficiencySlot() {
        Inventory inventory = client.player.getInventory();
        int bestSlot = -1;
        int bestLevel = 0;
        var efficiency = client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.EFFICIENCY);
        if (efficiency.isEmpty()) return -1;
        for (int slot = 0; slot < 9; ++slot) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            int level = EnchantmentHelper.getItemEnchantmentLevel(efficiency.get(), stack);
            if (level > bestLevel) {
                bestLevel = level;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }

    private int findFastestToolSlot(BlockState state) {
        Inventory inventory = client.player.getInventory();
        int bestSlot = -1;
        float bestSpeed = 1.0F;
        for (int slot = 0; slot < 9; ++slot) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            float speed = stack.getDestroySpeed(state);
            if (speed > bestSpeed) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }
        return bestSlot;
    }
}
