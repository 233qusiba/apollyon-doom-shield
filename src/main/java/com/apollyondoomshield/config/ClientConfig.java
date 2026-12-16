package com.apollyondoomshield.config;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Client-side settings. The mod intentionally does not depend on Configured;
 * Configured discovers these values through Forge's normal config system.
 */
public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLE_UI_KEYBIND;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("ui");
        builder.comment(
                "Whether to enable the key binding that opens the Apollyon Doom Shield management screen.",
                "When disabled, the key binding and its category are hidden from Controls and pressing the key does nothing."
        );
        ENABLE_UI_KEYBIND = builder
                .translation("config.apollyon_doom_shield.enable_ui_keybind")
                .define("enableUiKeybind", true);
        builder.pop();
        SPEC = builder.build();
    }

    private ClientConfig() {
    }

    public static boolean isUiKeybindEnabled() {
        return !SPEC.isLoaded() || ENABLE_UI_KEYBIND.get();
    }
}
