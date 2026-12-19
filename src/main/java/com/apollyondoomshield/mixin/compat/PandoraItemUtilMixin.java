package com.apollyondoomshield.mixin.compat;

import com.apollyondoomshield.compat.CuriosCompatUtil;
import com.apollyondoomshield.compat.InertCurios;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The Pandora necklace/bracelet can hold charms in its own inventory. If the
 * holder itself is inert, it must not count as a worn Pandora holder.
 */
@Pseudo
@Mixin(targets = "com.blessingofpandora.PandoraItemUtil", remap = false)
public abstract class PandoraItemUtilMixin {
    @Inject(
            method = "isWearingPandoraHolder(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void apollyonDoomShield$isWearingPandoraHolder(
            LivingEntity entity,
            CallbackInfoReturnable<Boolean> cir
    ) {
        final boolean[] found = {false};
        CuriosCompatUtil.forEachRawCurio(entity, (identifier, index, stack, handler) -> {
            if (stack.isEmpty() || InertCurios.shouldDisableFor(entity, stack)) {
                return false;
            }
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (id != null && "pandora".equals(id.getNamespace())
                    && ("pandora_necklace".equals(id.getPath()) || "pandora_bracelet".equals(id.getPath()))) {
                found[0] = true;
                return true;
            }
            return false;
        });
        cir.setReturnValue(found[0]);
    }
}
