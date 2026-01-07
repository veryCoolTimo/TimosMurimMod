package com.timo.murim.registry;

import com.timo.murim.TimosMurim;
import com.timo.murim.block.InscriptionTableBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

import java.util.function.Function;

public class ModBlocks {

    // Inscription Table - for loadout and manual reading
    public static final Block INSCRIPTION_TABLE = register(
            "inscription_table",
            InscriptionTableBlock::new,
            AbstractBlock.Settings.create()
                    .strength(2.5f)
                    .sounds(BlockSoundGroup.WOOD)
                    .nonOpaque()
    );

    // Training Dummy - for safe technique practice
    public static final Block TRAINING_DUMMY = register(
            "training_dummy",
            Block::new,
            AbstractBlock.Settings.create()
                    .strength(2.0f)
                    .sounds(BlockSoundGroup.WOOD)
    );

    private static Block register(String name, Function<AbstractBlock.Settings, Block> factory, AbstractBlock.Settings settings) {
        Identifier id = Identifier.of(TimosMurim.MOD_ID, name);
        Block block = factory.apply(settings);

        // Register block
        Registry.register(Registries.BLOCK, id, block);

        // Register block item
        Item.Settings itemSettings = new Item.Settings();
        BlockItem blockItem = new BlockItem(block, itemSettings);
        Registry.register(Registries.ITEM, id, blockItem);

        return block;
    }

    public static void initialize() {
        TimosMurim.LOGGER.info("Registering Murim blocks...");

        // Add to creative tab
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(INSCRIPTION_TABLE);
            entries.add(TRAINING_DUMMY);
        });
    }
}
