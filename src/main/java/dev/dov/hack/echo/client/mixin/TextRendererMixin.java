package dev.dov.hack.echo.client.mixin;

import dev.dov.hack.echo.client.event.render.TextTransformEvent;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.FormattedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Font.class)
public abstract class TextRendererMixin {
    @ModifyVariable(method = "prepare(Ljava/lang/String;FFIZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private String modifyPrepare(String text) {
        return TextTransformEvent.transform(text);
    }

    @ModifyVariable(method = "prepare(Lnet/minecraft/util/FormattedCharSequence;FFIZZI)Lnet/minecraft/client/gui/Font$PreparedText;", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence modifyPrepare(FormattedCharSequence text) {
        return TextTransformEvent.transform(text);
    }

    @ModifyVariable(method = "getWidth(Ljava/lang/String;)I", at = @At("HEAD"), argsOnly = true)
    private String modifyGetWidth(String text) {
        return TextTransformEvent.transform(text);
    }

    @ModifyVariable(method = "getWidth(Lnet/minecraft/network/chat/FormattedText;)I", at = @At("HEAD"), argsOnly = true)
    private FormattedText modifyGetWidth(FormattedText text) {
        return TextTransformEvent.transform(text);
    }

    @ModifyVariable(method = "getWidth(Lnet/minecraft/util/FormattedCharSequence;)I", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence modifyGetWidth(FormattedCharSequence text) {
        return TextTransformEvent.transform(text);
    }
}
