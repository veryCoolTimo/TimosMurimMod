package com.timo.murim.registry;

import com.timo.murim.TimosMurim;
import com.timo.murim.data.PlayerMurimData;
import com.timo.murim.block.InscriptionTableBlock;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * Manages player data attachments and tick updates
 */
public class ModAttachments {

    public static final AttachmentType<PlayerMurimData> MURIM_DATA = AttachmentRegistry
            .<PlayerMurimData>builder()
            .initializer(PlayerMurimData::new)
            .copyOnDeath()
            .buildAndRegister(Identifier.of(TimosMurim.MOD_ID, "murim_data"));

    /**
     * Get player's murim data
     */
    public static PlayerMurimData getData(ServerPlayerEntity player) {
        return player.getAttachedOrCreate(MURIM_DATA);
    }

    /**
     * Tick player's murim data (called every server tick)
     */
    public static void tickPlayer(ServerPlayerEntity player) {
        PlayerMurimData data = getData(player);

        // Skip if mortal (no dantian)
        if (!data.getRealm().hasDantian()) {
            return;
        }

        // Check if meditating (sneaking near inscription table)
        boolean meditating = isPlayerMeditating(player);

        // Regen Qi (1/20th per tick since 20 ticks = 1 second)
        float deltaSeconds = 1.0f / 20.0f;
        data.regenQi(deltaSeconds, meditating);

        // Regen stability if meditating
        if (meditating) {
            data.regenStability(deltaSeconds);
        }
    }

    /**
     * Check if player is meditating (sneaking near inscription table)
     */
    private static boolean isPlayerMeditating(ServerPlayerEntity player) {
        if (!player.isSneaking()) {
            return false;
        }

        // Check for inscription table within 3 blocks
        BlockPos playerPos = player.getBlockPos();
        for (int x = -3; x <= 3; x++) {
            for (int y = -2; y <= 2; y++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos checkPos = playerPos.add(x, y, z);
                    BlockState state = player.getWorld().getBlockState(checkPos);
                    if (state.getBlock() instanceof InscriptionTableBlock) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public static void initialize() {
        TimosMurim.LOGGER.info("Registering Murim attachments...");
        // Attachment is registered via the static field
    }
}
