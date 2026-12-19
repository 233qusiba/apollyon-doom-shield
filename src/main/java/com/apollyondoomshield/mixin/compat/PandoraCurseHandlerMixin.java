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

/**
 * Blessing of Pandora's curse-enchantment max-health penalty scans Curios
 * directly. Skip inert curios in that scan.
 */
@Pseudo
@Mixin(targets = "com.blessingofpandora.PandoraCurseHandler", remap = false)
public abstract class PandoraCurseHandlerMixin {
    private static final ThreadLocal<Player> CURRENT_PLAYER = new ThreadLocal<>();

    @Inject(
            method = "countPandoraCurseItems(Lnet/minecraft/world/entity/player/Player;)I",
            at = @At("HEAD"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$beforeCount(Player player, CallbackInfo ci) {
        CURRENT_PLAYER.set(player);
    }

    @Inject(
            method = "countPandoraCurseItems(Lnet/minecraft/world/entity/player/Player;)I",
            at = @At("RETURN"),
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$afterCount(Player player, CallbackInfo ci) {
        CURRENT_PLAYER.remove();
    }

    @Redirect(
            method = "countPandoraCurseItems(Lnet/minecraft/world/entity/player/Player;)I",
            at = @At(
                    value = "INVOKE",
                    target = "Ltop/theillusivec4/curios/api/type/inventory/IDynamicStackHandler;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"
            ),
            remap = false,
            require = 0
    )
    private static ItemStack apollyonDoomShield$filterCurseStack(IDynamicStackHandler handler, int index) {
        ItemStack stack = handler.getStackInSlot(index);
        Player player = CURRENT_PLAYER.get();
        return player != null && InertCurios.shouldDisableFor(player, stack) ? ItemStack.EMPTY : stack;
    }
}
