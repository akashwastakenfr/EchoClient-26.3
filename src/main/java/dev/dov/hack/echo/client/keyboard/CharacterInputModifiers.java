package dev.dov.hack.echo.client.keyboard;

import net.minecraft.client.input.CharacterEvent;

public final class CharacterInputModifiers {
    private CharacterInputModifiers() {
    }

    public static int modifiers(CharacterEvent input) {
        return 0 /* modifiers unavailable on 26.3 CharacterEvent */;
    }
}
