package com.apollyondoomshield.mixin;

import net.minecraftforge.fml.ModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Optional compatibility mixins are only applied when their target mod is
 * present. The core Curios/RevelationFix mixins are always applied.
 */
public final class ApollyonMixinPlugin implements IMixinConfigPlugin {
    private static final Map<String, String[]> OPTIONAL_TARGETS = new HashMap<>();

    static {
        OPTIONAL_TARGETS.put("L2HostilityCurioCompatMixin", new String[]{"l2hostility"});
        OPTIONAL_TARGETS.put("ElytraSlotCommonModMixin", new String[]{"elytraslot"});
        OPTIONAL_TARGETS.put("IcyBypassAccessoryHandlerMixin", new String[]{"icy_l2hostility_small_extra"});
        OPTIONAL_TARGETS.put("IcyCharmStorageMixin", new String[]{"icy_l2hostility_small_extra"});
        OPTIONAL_TARGETS.put("CelestialCurioCacheMixin", new String[]{"celestial_artifacts"});
        OPTIONAL_TARGETS.put("TotemHelperMixin", new String[]{
                "l2damagetracker", "l2hostility", "l2artifacts", "l2complements",
                "curseofpandora", "celestial_core", "celestial_artifacts",
                "apotheotic_hostility", "blessingofpandora", "icy_l2hostility_small_extra"
        });
        OPTIONAL_TARGETS.put("BlessingBenefitsMixin", new String[]{"blessingofpandora"});
        OPTIONAL_TARGETS.put("BlessingEnchantmentLevelsMixin", new String[]{"blessingofpandora"});
        OPTIONAL_TARGETS.put("PandoraCurseHandlerMixin", new String[]{"blessingofpandora"});
        OPTIONAL_TARGETS.put("PandoraItemUtilMixin", new String[]{"blessingofpandora"});
        OPTIONAL_TARGETS.put("WornPandoraSlotMixin", new String[]{"blessingofpandora"});
        OPTIONAL_TARGETS.put("TheLongTravailRainStateMixin", new String[]{"the_long_travail"});
        OPTIONAL_TARGETS.put("TheLongTravailMaintenanceMixin", new String[]{"the_long_travail"});
        OPTIONAL_TARGETS.put("TheLongTravailSeaBottleMixin", new String[]{"the_long_travail"});
        OPTIONAL_TARGETS.put("EnigmaticTravelerHatMixin", new String[]{"enigmaticenhance"});
        OPTIONAL_TARGETS.put("CurseOfPandoraSlotAdderMixin", new String[]{"curseofpandora"});
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String simpleName = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        String[] requiredMods = OPTIONAL_TARGETS.get(simpleName);
        if (requiredMods == null) {
            return true;
        }
        try {
            for (String modId : requiredMods) {
                if (ModList.get().isLoaded(modId)) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            // If the mod list is not available yet, skip optional mixins rather
            // than failing the core mixin configuration.
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
