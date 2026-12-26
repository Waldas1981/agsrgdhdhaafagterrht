package com.example.pvpstarter;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Common Fabric entry point; the actual GUI is registered by the client entry point. */
public final class PvpStarterMod implements ModInitializer {
    public static final String MOD_ID = "pvp_starter_fabric";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("PvP Practice Starter (Fabric) initialized");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
