package dev.dov.hack.echo.client.modules.impl.internals;

import dev.dov.hack.echo.client.event.Subscribe;
import dev.dov.hack.echo.client.event.network.PacketReceiveEvent;
import dev.dov.hack.echo.client.modules.Module;
import dev.dov.hack.echo.client.modules.ModuleInfo;
import dev.dov.hack.echo.client.utils.chat.ChatHudMessages;
import dev.dov.hack.echo.client.utils.strings.Concat;
import net.minecraft.network.protocol.common.ClientboundPingPacket;
import net.minecraft.network.chat.Component;

public class Transactions extends Module {
    private static final String TRANSACTION_PREFIX = "Transaction Packet: ";

    public Transactions() {
        super(new ModuleInfo(dev.dov.hack.echo.client.init.CatalogText.literal("Transactions"), dev.dov.hack.echo.client.init.CatalogText.literal("Transaction packet logging. Useful for figuring out the anticheat of a server"), dev.dov.hack.echo.client.modules.ModuleCategory.INTERNALS, false));
    }

    @Subscribe
    private void onPacketReceive(PacketReceiveEvent event) {
        if (event.getPacket() instanceof ClientboundPingPacket) {
            client.execute(() -> logTransaction(event));
        }
    }

    private static void logTransaction(PacketReceiveEvent event) {
        int parameter = ((ClientboundPingPacket) event.getPacket()).getId();
        Component message = Component.translationArg(Concat.sequences(TRANSACTION_PREFIX, Concat.integer(parameter)).toString());
        ChatHudMessages.addMessage(message);
    }

}
