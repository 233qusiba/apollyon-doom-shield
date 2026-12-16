package com.apollyondoomshield.client;

import com.apollyondoomshield.ApollyonDoomShield;
import com.apollyondoomshield.config.ClientConfig;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ApollyonDoomShield.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class KeyBindings {
    private static final String CATEGORY = "key.categories.apollyon_doom_shield";

    public static final KeyMapping OPEN = new KeyMapping(
            "key.apollyon_doom_shield.open",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_I,
            CATEGORY
    ) {
        @Override
        public String getCategory() {
            // Controlling hides key mappings whose category ends in ".hidden" (as well
            // as their category header). Vanilla needs KeyBindsListMixin for the same.
            return ClientConfig.isUiKeybindEnabled() ? CATEGORY : CATEGORY + ".hidden";
        }
    };

    private KeyBindings() {
    }

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN);
    }
}
