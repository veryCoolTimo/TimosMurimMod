package com.timo.murim;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TimosMurim implements ModInitializer {
    public static final String MOD_ID = "timosmurim";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Timo's Murim...");

        // TODO: Register items (scrolls, manuals, pills)
        // TODO: Register blocks (Inscription Table, Training Dummy)
        // TODO: Register player data (Qi, Stability, Body, Insight)
        // TODO: Register techniques system
        // TODO: Register networking

        LOGGER.info("Timo's Murim initialized!");
    }
}
