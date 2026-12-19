package com.apollyondoomshield.mixin;

import com.apollyondoomshield.client.KeyBindings;
import com.apollyondoomshield.config.ClientConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.List;

/**
 * Hides this mod's key mapping (and its category when it is the only entry)
 * from the vanilla Controls list when the client config disables it.
 * The Controlling mod uses its own list; its ".hidden" category convention is
 * handled by the KeyMapping subclass instead.
 */
@Mixin(targets = "net.minecraft.client.gui.screens.controls.KeyBindsList")
public abstract class KeyBindsListMixin {
    @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
    private void apollyonDoomShield$hideKeybind(
            KeyBindsScreen screen,
            Minecraft minecraft,
            CallbackInfo callbackInfo
    ) {
        if (ClientConfig.isUiKeybindEnabled()) {
            return;
        }
        // Do not call clone() on a KeyMapping[] inside a mixin handler: Mixin 0.8.5
        // tries to resolve the array class for the INVOKEVIRTUAL owner and fails with
        // an NPE in ClassInfo.forName. Arrays.copyOf keeps the method owner a normal class.
        KeyMapping[] sorted = Arrays.copyOf(
                minecraft.options.keyMappings,
                minecraft.options.keyMappings.length
        );
        Arrays.sort(sorted);

        int nextEntry = 0;
        int keyEntryIndex = -1;
        int categoryEntryIndex = -1;
        String currentCategory = null;
        for (int i = 0; i < sorted.length; i++) {
            KeyMapping mapping = sorted[i];
            String category = mapping.getCategory();
            boolean categoryChanged = !category.equals(currentCategory);
            if (categoryChanged) {
                currentCategory = category;
                nextEntry++;
            }
            if (mapping == KeyBindings.OPEN) {
                keyEntryIndex = nextEntry;
                boolean previousDifferent = i == 0 || !sorted[i - 1].getCategory().equals(category);
                boolean nextDifferent = i + 1 >= sorted.length || !sorted[i + 1].getCategory().equals(category);
                if (categoryChanged && previousDifferent && nextDifferent) {
                    categoryEntryIndex = nextEntry - 1;
                }
                break;
            }
            nextEntry++;
        }
        if (keyEntryIndex < 0) {
            return;
        }

        List<?> entries = ((AbstractSelectionList<?>) (Object) this).children();
        if (keyEntryIndex < entries.size()) {
            entries.remove(keyEntryIndex);
            if (categoryEntryIndex >= 0 && categoryEntryIndex < entries.size()) {
                entries.remove(categoryEntryIndex);
            }
        }
    }
}
