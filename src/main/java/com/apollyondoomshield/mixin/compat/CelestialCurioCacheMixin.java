package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.lang.reflect.Field;

/**
 * Celestial Artifacts caches all curio stacks every tick and builds its
 * feature set from that cache. Hide inert stacks from that cache so item
 * features, set effects and attack/defence tokens stop being backed by them.
 */
@Pseudo
@Mixin(targets = "com.xiaoyue.celestial_artifacts.content.core.modular.CurioCacheCap", remap = false)
public abstract class CelestialCurioCacheMixin {
    private static final ThreadLocal<Player> CURRENT_PLAYER = new ThreadLocal<>();
    private static Field playerField;

    private static Field playerField() {
        if (playerField == null) {
            try {
                Class<?> base = Class.forName(
                        "dev.xkmc.l2library.capability.player.PlayerCapabilityTemplate",
                        false,
                        CelestialCurioCacheMixin.class.getClassLoader()
                );
                playerField = base.getField("player");
            } catch (Throwable ignored) {
                playerField = null;
            }
        }
        return playerField;
    }

    @Inject(method = "refresh", at = @At("HEAD"), remap = false, require = 0)
    private void apollyonDoomShield$beforeRefresh(CallbackInfo ci) {
        Field field = playerField();
        if (field == null) {
            CURRENT_PLAYER.remove();
            return;
        }
        try {
            CURRENT_PLAYER.set((Player) field.get(this));
        } catch (Throwable ignored) {
            CURRENT_PLAYER.remove();
        }
    }

    @Inject(method = "refresh", at = @At("RETURN"), remap = false, require = 0)
    private void apollyonDoomShield$afterRefresh(CallbackInfo ci) {
        CURRENT_PLAYER.remove();
    }

    @Redirect(
            method = "refresh",
            at = @At(
                    value = "INVOKE",
                    target = "Ltop/theillusivec4/curios/api/type/inventory/IDynamicStackHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false,
            require = 0
    )
    private ItemStack apollyonDoomShield$filterStack(IDynamicStackHandler handler, int index) {
        ItemStack stack = handler.getStackInSlot(index);
        Player player = CURRENT_PLAYER.get();
        return player != null && InertCurios.shouldDisableFor(player, stack) ? ItemStack.EMPTY : stack;
    }
}
