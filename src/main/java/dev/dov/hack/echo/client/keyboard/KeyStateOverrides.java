package dev.dov.hack.echo.client.keyboard;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.KeyMapping;

public final class KeyStateOverrides {
    private static final long OVERRIDE_LIFETIME_NANOS = 75_000_000L;
    private static final Map<KeyMapping, KeyOverride> overrides = new ConcurrentHashMap<>();
    private static final String BOUND_KEY_BRIDGE_METHOD = "bridge$getKey";
    private static Method boundKeyBridge;

    private KeyStateOverrides() {
    }

    
    public static void setPressed(KeyMapping binding, boolean pressed) {
        overrides.put(binding, new KeyOverride(pressed, System.nanoTime() + OVERRIDE_LIFETIME_NANOS));
    }

    
    public static boolean isPressed(KeyMapping binding) {
        Boolean override = activeOverride(binding);
        return override == null ? binding.isDown() : override;
    }

    
    public static Boolean pressedActionForMouseButton(int code) {
        Options options = Minecraft.getInstance().options;
        if (options == null) {
            return null;
        }
        InputKey key = InputKey.fromMouseCode(code);
        for (KeyMapping binding : new KeyMapping[]{options.keyAttack, options.keyUse}) {
            if (KeybindingCache.getKey(binding) == key && isPressed(binding)) {
                return true;
            }
        }
        return null;
    }

    
    public static Boolean forBoundKey(Object key) {
        for (KeyMapping binding : overrides.keySet()) {
            if (readBoundKey(binding) == key) {
                return activeOverride(binding);
            }
        }
        return null;
    }

    private static Boolean activeOverride(KeyMapping binding) {
        KeyOverride override = overrides.get(binding);
        if (override == null) {
            return null;
        }
        if (override.expiresAtNanos() >= System.nanoTime()) {
            return override.pressed();
        }
        overrides.remove(binding, override);
        return null;
    }

    private static Object readBoundKey(KeyMapping binding) {
        try {
            if (boundKeyBridge == null) {
                boundKeyBridge = binding.getClass().getMethod(BOUND_KEY_BRIDGE_METHOD);
            }
            return boundKeyBridge.invoke(binding);
        } catch (ReflectiveOperationException exception) {
            return null;
        }
    }
}
