package com.apollyondoomshield.mixin;

import com.apollyondoomshield.data.ProtectionState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.util.LazyOptional;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * RevelationFix's processInventory() obtains the player's Curios inventory and
 * removes every non-whitelisted curio. When the "keep but inert" mode is on,
 * skip only that curio processing. Inventory and armor confiscation are left
 * untouched.
 */
@Pseudo
@Mixin(targets = "com.mega.revelationfix.common.apollyon.common.PlayerTickrateExecutor")
public abstract class PlayerCurioConfiscationMixin {
    @Redirect(
            method = "processInventory(Lnet/minecraft/world/entity/player/Player;Lcom/mega/revelationfix/common/apollyon/common/PlayerTickrateExecutor$InventoryWork;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ltop/theillusivec4/curios/api/CuriosApi;getCuriosInventory(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraftforge/common/util/LazyOptional;"
            ),
            remap = false,
            require = 0
    )
    private static LazyOptional<ICuriosItemHandler> apollyonDoomShield$skipCurioConfiscation(LivingEntity entity) {
        if (ProtectionState.isInertCurios()) {
            return LazyOptional.empty();
        }
        return CuriosApi.getCuriosInventory(entity);
    }
}
