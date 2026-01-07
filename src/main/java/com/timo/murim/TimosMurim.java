package com.timo.murim;

import com.timo.murim.registry.ModBlocks;
import com.timo.murim.registry.ModAttachments;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TimosMurim implements ModInitializer {
    public static final String MOD_ID = "timosmurim";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Initializing Timo's Murim...");

        // Register attachments (player data)
        ModAttachments.initialize();

        // Register blocks
        ModBlocks.initialize();

        // Register server tick for meditation/regen
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            server.getPlayerManager().getPlayerList().forEach(player -> {
                ModAttachments.tickPlayer(player);
            });
        });

        // TODO: Register items (scrolls, manuals, pills)
        // TODO: Register techniques system
        // TODO: Register networking

        LOGGER.info("Timo's Murim initialized!");
    }
}
