package com.apollyondoomshield;

import com.apollyondoomshield.config.ClientConfig;
import com.apollyondoomshield.network.NetworkHandler;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ApollyonDoomShield.MODID)
public final class ApollyonDoomShield {
    public static final String MODID = "apollyon_doom_shield";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ApollyonDoomShield(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        NetworkHandler.register();
        LOGGER.info("Apollyon Doom Shield loaded");
    }
}
