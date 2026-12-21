package dev.dov.hack.echo.client.settings;

import dev.dov.hack.echo.client.MinecraftAccess;
import dev.dov.hack.echo.client.settings.list.RegistryEntryGroup;
import dev.dov.hack.echo.client.utils.items.ItemGroups;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.registries.BuiltInRegistries;

public class ItemListSetting extends RegistryListSetting<Item> implements MinecraftAccess {
    public ItemListSetting(CharSequence label) {
        super(label, () -> BuiltInRegistries.ITEM);
    }

    public ItemListSetting(CharSequence label, Predicate<Object> visibleWhen) {
        super(label, () -> BuiltInRegistries.ITEM, visibleWhen);
    }

    @Override
    public String getTypeId() {
        return "itm";
    }

    @Override
    public List<RegistryEntryGroup<Item>> getGroups() {
        return ItemGroups.copyGroups();
    }

    @Override
    public Function<Item, String> getEntryLabel() {
        return item -> new ItemStack(item).getHoverName().getString();
    }

    public boolean acceptsHeldItem() {
        if (getSelectedCount() == 0) {
            return true;
        }
        if (MinecraftAccess.CLIENT().player == null) {
            return false;
        }
        ItemStack stack = MinecraftAccess.CLIENT().player.getMainHandItem();
        return isEntrySelected(stack.isEmpty() ? Items.AIR : stack.getItem());
    }
}
