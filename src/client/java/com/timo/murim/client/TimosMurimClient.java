package com.timo.murim.client;

import net.fabricmc.api.ClientModInitializer;
import com.timo.murim.TimosMurim;

public class TimosMurimClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        TimosMurim.LOGGER.info("Initializing Timo's Murim Client...");

        // TODO: Register keybindings (R - technique hotbar, N - journal)
        // TODO: Register HUD rendering (Qi bar, technique slots)
        // TODO: Register VFX system
        // TODO: Register ritual overlay

        TimosMurim.LOGGER.info("Timo's Murim Client initialized!");
    }
}
