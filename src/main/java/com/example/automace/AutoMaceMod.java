package com.example.automace;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoMaceMod implements ModInitializer {
    public static final String MOD_ID = "auto_mace";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Auto Mace initialized! Ready to smash with maximum velocity.");
    }
}
